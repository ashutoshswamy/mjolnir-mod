package com.mjolnir.mjolnir;

import com.mjolnir.mjolnir.init.ModCreativeTabs;
import com.mjolnir.mjolnir.init.ModEntities;
import com.mjolnir.mjolnir.init.ModItems;
import com.mjolnir.mjolnir.network.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;

@Mod(MjolnirMod.MOD_ID)
public class MjolnirMod {
    public static final String MOD_ID = "mjolnir";

    public MjolnirMod() {
        GeckoLib.initialize();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modBus);
        ModNetwork.register();
    }
}
