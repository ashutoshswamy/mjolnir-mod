package com.mjolnir.mjolnir.network.packet;

import com.mjolnir.mjolnir.ability.AbilityManager;
import com.mjolnir.mjolnir.ability.AbilityType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AbilityUseC2SPacket(AbilityType abilityType) {
    public static void encode(AbilityUseC2SPacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.abilityType);
    }

    public static AbilityUseC2SPacket decode(FriendlyByteBuf buf) {
        return new AbilityUseC2SPacket(buf.readEnum(AbilityType.class));
    }

    public static void handle(AbilityUseC2SPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> AbilityManager.tryActivate(player, packet.abilityType));
        }
        context.setPacketHandled(true);
    }
}
