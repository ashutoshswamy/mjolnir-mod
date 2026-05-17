package com.mjolnir.mjolnir.util;

import com.mojang.datafixers.util.Pair;
import com.mjolnir.mjolnir.ability.AbilityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class PlayerMjolnirData {
    public static final String ROOT = "mjolnir_data";
    public static final String THROWN = "thrown";
    public static final String THROWN_ENTITY_ID = "thrown_entity_id";
    public static final String THUNDER_MODE_UNTIL = "thunder_mode_until";
    public static final String FLIGHT_UNTIL = "flight_until";

    private PlayerMjolnirData() {
    }

    public static CompoundTag get(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT)) {
            root.put(ROOT, new CompoundTag());
        }
        return root.getCompound(ROOT);
    }

    public static String cooldownKey(AbilityType type) {
        return "cd_" + type.name().toLowerCase();
    }

    public static Pair<Boolean, Long> getCooldownState(Player player, AbilityType type, long now) {
        CompoundTag tag = get(player);
        long until = tag.getLong(cooldownKey(type));
        return Pair.of(now >= until, Math.max(0L, until - now));
    }
}
