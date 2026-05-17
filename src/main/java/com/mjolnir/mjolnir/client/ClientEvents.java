package com.mjolnir.mjolnir.client;

import com.mjolnir.mjolnir.MjolnirMod;
import com.mjolnir.mjolnir.ability.AbilityType;
import com.mjolnir.mjolnir.client.key.ModKeyMappings;
import com.mjolnir.mjolnir.client.render.MjolnirProjectileRenderer;
import com.mjolnir.mjolnir.init.ModEntities;
import com.mjolnir.mjolnir.network.ModNetwork;
import com.mjolnir.mjolnir.network.packet.AbilityUseC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MjolnirMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MJOLNIR_PROJECTILE.get(), MjolnirProjectileRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ModKeyMappings.LIGHTNING);
        event.register(ModKeyMappings.GROUND_SLAM);
        event.register(ModKeyMappings.FLIGHT);
        event.register(ModKeyMappings.THUNDER_MODE);
        event.register(ModKeyMappings.RECALL);
    }

    @Mod.EventBusSubscriber(modid = MjolnirMod.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) {
                return;
            }
            while (ModKeyMappings.LIGHTNING.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityUseC2SPacket(AbilityType.LIGHTNING_STRIKE));
            }
            while (ModKeyMappings.GROUND_SLAM.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityUseC2SPacket(AbilityType.GROUND_SLAM));
            }
            while (ModKeyMappings.FLIGHT.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityUseC2SPacket(AbilityType.FLIGHT));
            }
            while (ModKeyMappings.THUNDER_MODE.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityUseC2SPacket(AbilityType.THUNDER_MODE));
            }
            while (ModKeyMappings.RECALL.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityUseC2SPacket(AbilityType.RECALL));
            }
        }

        @SubscribeEvent
        public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
            if (event.getEntity().hasEffect(net.minecraft.world.effect.MobEffects.GLOWING)) {
                event.getPoseStack().scale(1.03F, 1.03F, 1.03F);
            }
        }
    }
}
