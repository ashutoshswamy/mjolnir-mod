package com.mjolnir.mjolnir.network;

import com.mjolnir.mjolnir.MjolnirMod;
import com.mjolnir.mjolnir.network.packet.AbilityUseC2SPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MjolnirMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(AbilityUseC2SPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AbilityUseC2SPacket::encode)
                .decoder(AbilityUseC2SPacket::decode)
                .consumerMainThread(AbilityUseC2SPacket::handle)
                .add();
    }
}
