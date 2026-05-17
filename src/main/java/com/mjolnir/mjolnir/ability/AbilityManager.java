package com.mjolnir.mjolnir.ability;

import com.mjolnir.mjolnir.entity.MjolnirProjectileEntity;
import com.mjolnir.mjolnir.init.ModEntities;
import com.mjolnir.mjolnir.init.ModItems;
import com.mjolnir.mjolnir.util.PlayerMjolnirData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class AbilityManager {
    private AbilityManager() {
    }

    public static boolean tryActivate(ServerPlayer player, AbilityType ability) {
        if (!isHoldingMjolnir(player)) {
            return false;
        }
        long now = player.level().getGameTime();
        if (!isReady(player, ability, now)) {
            return false;
        }

        return switch (ability) {
            case LIGHTNING_STRIKE -> lightningStrike(player, now);
            case GROUND_SLAM -> groundSlam(player, now);
            case FLIGHT -> startFlight(player, now);
            case THUNDER_MODE -> thunderMode(player, now);
            case RECALL -> recall(player, now);
        };
    }

    public static void tickPlayer(ServerPlayer player) {
        var data = PlayerMjolnirData.get(player);
        long now = player.level().getGameTime();

        if (now < data.getLong(PlayerMjolnirData.FLIGHT_UNTIL) && isHoldingMjolnir(player)) {
            Vec3 look = player.getLookAngle();
            Vec3 current = player.getDeltaMovement();
            Vec3 propelled = current.add(look.scale(0.09D)).add(0.0D, 0.03D, 0.0D);
            player.setDeltaMovement(propelled.x, Mth.clamp(propelled.y, -0.35D, 0.85D), propelled.z);
            player.hurtMarked = true;
            player.fallDistance = 0;
            if (now % 8 == 0) {
                ((ServerLevel) player.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY(0.6D), player.getZ(), 5, 0.25D, 0.25D, 0.25D, 0.02D);
            }
        }

        if (now < data.getLong(PlayerMjolnirData.THUNDER_MODE_UNTIL)) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30, 1, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 0, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false, true));
        }
    }

    public static boolean isThunderMode(Player player) {
        return player.level().getGameTime() < PlayerMjolnirData.get(player).getLong(PlayerMjolnirData.THUNDER_MODE_UNTIL);
    }

    private static boolean lightningStrike(ServerPlayer player, long now) {
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, EntitySelector.NO_SPECTATORS, 40.0D);
        if (!(hit instanceof BlockHitResult blockHitResult)) {
            return false;
        }
        BlockPos strikePos = blockHitResult.getBlockPos().above();
        summonLightning((ServerLevel) player.level(), strikePos, player);
        AABB area = new AABB(strikePos).inflate(3.0D, 2.5D, 3.0D);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive())) {
            target.hurt(player.damageSources().indirectMagic(player, player), 8.0F);
        }
        player.level().playSound(null, strikePos, SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.0F);
        setCooldown(player, AbilityType.LIGHTNING_STRIKE, now, 60);
        player.getCooldowns().addCooldown(ModItems.MJOLNIR.get(), 12);
        return true;
    }

    private static boolean groundSlam(ServerPlayer player, long now) {
        if (!player.onGround()) {
            return false;
        }
        ServerLevel level = (ServerLevel) player.level();
        Vec3 center = player.position();
        AABB area = new AABB(center, center).inflate(4.5D, 2.0D, 4.5D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
            Vec3 away = target.position().subtract(center).normalize().scale(0.9D);
            target.knockback(1.2F, -away.x, -away.z);
            target.hurt(player.damageSources().playerAttack(player), 9.0F);
            if (isThunderMode(player)) {
                summonLightning(level, target.blockPosition(), player);
            }
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, center.x, center.y + 0.15D, center.z, 35, 1.2D, 0.1D, 1.2D, 0.06D);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.9F);
        setCooldown(player, AbilityType.GROUND_SLAM, now, 70);
        player.getCooldowns().addCooldown(ModItems.MJOLNIR.get(), 16);
        return true;
    }

    private static boolean startFlight(ServerPlayer player, long now) {
        PlayerMjolnirData.get(player).putLong(PlayerMjolnirData.FLIGHT_UNTIL, now + 80);
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.7F, 0.85F);
        setCooldown(player, AbilityType.FLIGHT, now, 140);
        player.getCooldowns().addCooldown(ModItems.MJOLNIR.get(), 10);
        return true;
    }

    private static boolean thunderMode(ServerPlayer player, long now) {
        PlayerMjolnirData.get(player).putLong(PlayerMjolnirData.THUNDER_MODE_UNTIL, now + 220);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.0F);
        setCooldown(player, AbilityType.THUNDER_MODE, now, 360);
        player.getCooldowns().addCooldown(ModItems.MJOLNIR.get(), 20);
        return true;
    }

    private static boolean recall(ServerPlayer player, long now) {
        var data = PlayerMjolnirData.get(player);
        if (!data.getBoolean(PlayerMjolnirData.THROWN)) {
            return false;
        }
        Entity entity = player.level().getEntity(data.getInt(PlayerMjolnirData.THROWN_ENTITY_ID));
        if (entity instanceof MjolnirProjectileEntity projectile) {
            projectile.startRecall();
            setCooldown(player, AbilityType.RECALL, now, 8);
            player.getCooldowns().addCooldown(ModItems.MJOLNIR.get(), 6);
            return true;
        }
        data.putBoolean(PlayerMjolnirData.THROWN, false);
        data.remove(PlayerMjolnirData.THROWN_ENTITY_ID);
        return false;
    }

    public static boolean throwHammer(ServerPlayer player, ItemStack stack) {
        var data = PlayerMjolnirData.get(player);
        if (data.getBoolean(PlayerMjolnirData.THROWN)) {
            return false;
        }
        Level level = player.level();
        MjolnirProjectileEntity projectile = new MjolnirProjectileEntity(ModEntities.MJOLNIR_PROJECTILE.get(), level);
        projectile.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
        projectile.setOwner(player);
        projectile.setItem(stack.copyWithCount(1));
        projectile.setDeltaMovement(player.getLookAngle().scale(1.7D));
        level.addFreshEntity(projectile);
        data.putBoolean(PlayerMjolnirData.THROWN, true);
        data.putInt(PlayerMjolnirData.THROWN_ENTITY_ID, projectile.getId());
        player.getCooldowns().addCooldown(ModItems.MJOLNIR.get(), 8);
        return true;
    }

    public static void clearThrownState(Player player) {
        var data = PlayerMjolnirData.get(player);
        data.putBoolean(PlayerMjolnirData.THROWN, false);
        data.remove(PlayerMjolnirData.THROWN_ENTITY_ID);
    }

    private static void summonLightning(ServerLevel level, BlockPos pos, ServerPlayer cause) {
        LightningBolt bolt = new LightningBolt(net.minecraft.world.entity.EntityType.LIGHTNING_BOLT, level);
        bolt.moveTo(Vec3.atBottomCenterOf(pos));
        bolt.setCause(cause);
        level.addFreshEntity(bolt);
    }

    private static boolean isHoldingMjolnir(Player player) {
        return player.getMainHandItem().is(ModItems.MJOLNIR.get());
    }

    private static boolean isReady(Player player, AbilityType ability, long now) {
        return PlayerMjolnirData.getCooldownState(player, ability, now).getFirst();
    }

    private static void setCooldown(Player player, AbilityType ability, long now, int ticks) {
        PlayerMjolnirData.get(player).putLong(PlayerMjolnirData.cooldownKey(ability), now + ticks);
    }
}
