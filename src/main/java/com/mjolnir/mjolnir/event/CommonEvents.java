package com.mjolnir.mjolnir.event;

import com.mjolnir.mjolnir.MjolnirMod;
import com.mjolnir.mjolnir.ability.AbilityManager;
import com.mjolnir.mjolnir.entity.MjolnirProjectileEntity;
import com.mjolnir.mjolnir.init.ModItems;
import com.mjolnir.mjolnir.util.PlayerMjolnirData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MjolnirMod.MOD_ID)
public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        AbilityManager.tickPlayer(player);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getEntity().getPersistentData().put(PlayerMjolnirData.ROOT, event.getOriginal().getPersistentData().getCompound(PlayerMjolnirData.ROOT).copy());
    }

    @SubscribeEvent
    public static void onDamage(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (!player.getMainHandItem().is(ModItems.MJOLNIR.get()) || !AbilityManager.isThunderMode(player)) {
            return;
        }
        event.setAmount(event.getAmount() + 3.5F);
        if (!player.level().isClientSide && player.level().random.nextFloat() < 0.25F) {
            LivingEntity target = event.getEntity();
            net.minecraft.world.entity.LightningBolt bolt =
                    new net.minecraft.world.entity.LightningBolt(net.minecraft.world.entity.EntityType.LIGHTNING_BOLT, (net.minecraft.server.level.ServerLevel) player.level());
            bolt.moveTo(target.position());
            bolt.setCause(player instanceof ServerPlayer sp ? sp : null);
            player.level().addFreshEntity(bolt);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var data = PlayerMjolnirData.get(player);
        if (data.getBoolean(PlayerMjolnirData.THROWN)) {
            if (player.level().getEntity(data.getInt(PlayerMjolnirData.THROWN_ENTITY_ID)) instanceof MjolnirProjectileEntity projectile) {
                projectile.discard();
            }
            AbilityManager.clearThrownState(player);
        }
    }
}
