package com.mjolnir.mjolnir.entity;

import com.mjolnir.mjolnir.ability.AbilityManager;
import com.mjolnir.mjolnir.init.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MjolnirProjectileEntity extends ThrowableItemProjectile implements GeoEntity {
    private static final EntityDataAccessor<Boolean> RECALLING = SynchedEntityData.defineId(MjolnirProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MjolnirProjectileEntity(EntityType<? extends MjolnirProjectileEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        Entity owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            discard();
            return;
        }

        if (isRecalling() || this.tickCount > 35) {
            setRecalling(true);
            Vec3 target = owner.getEyePosition().add(owner.getLookAngle().scale(0.45D));
            Vec3 toOwner = target.subtract(position());
            Vec3 desired = toOwner.normalize().scale(1.85D);
            Vec3 smoothed = getDeltaMovement().scale(0.85D).add(desired.scale(0.22D));
            setDeltaMovement(smoothed);
            if (toOwner.lengthSqr() < 1.4D) {
                level().playSound(null, owner.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.8F, 1.0F);
                if (owner instanceof Player player) {
                    AbilityManager.clearThrownState(player);
                }
                discard();
                return;
            }
        }

        if (getDeltaMovement().lengthSqr() < 0.08D) {
            setDeltaMovement(getDeltaMovement().scale(1.04D));
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            setRecalling(true);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) {
            return;
        }

        Entity owner = getOwner();
        Entity target = result.getEntity();
        if (!(owner instanceof LivingEntity livingOwner) || target == owner) {
            return;
        }

        DamageSource source = damageSources().trident(this, livingOwner);
        boolean thunderMode = livingOwner instanceof Player playerOwner && AbilityManager.isThunderMode(playerOwner);
        float damage = thunderMode ? 14.0F : 10.0F;
        target.hurt(source, damage);
        if (target instanceof LivingEntity livingTarget && level() instanceof ServerLevel serverLevel && thunderMode) {
            net.minecraft.world.entity.LightningBolt bolt = new net.minecraft.world.entity.LightningBolt(EntityType.LIGHTNING_BOLT, serverLevel);
            bolt.moveTo(livingTarget.position());
            bolt.setCause(livingOwner instanceof net.minecraft.server.level.ServerPlayer sp ? sp : null);
            serverLevel.addFreshEntity(bolt);
        }
        setRecalling(true);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.MJOLNIR.get();
    }

    public void startRecall() {
        setRecalling(true);
    }

    public boolean isRecalling() {
        return entityData.get(RECALLING);
    }

    private void setRecalling(boolean recalling) {
        entityData.set(RECALLING, recalling);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(RECALLING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Recalling", isRecalling());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setRecalling(tag.getBoolean("Recalling"));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "hammer_spin", 0, state -> {
            state.setAnimation(RawAnimation.begin().thenLoop("animation.mjolnir_projectile.spin"));
            return software.bernie.geckolib.core.object.PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
