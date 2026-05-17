package com.mjolnir.mjolnir.init;

import com.mjolnir.mjolnir.MjolnirMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MjolnirMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MJOLNIR_TAB = CREATIVE_MODE_TABS.register("mjolnir_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mjolnir"))
                    .icon(() -> new ItemStack(ModItems.MJOLNIR.get()))
                    .displayItems((params, output) -> output.accept(ModItems.MJOLNIR.get()))
                    .build());
}
