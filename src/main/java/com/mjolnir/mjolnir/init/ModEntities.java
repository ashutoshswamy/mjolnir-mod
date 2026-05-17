package com.mjolnir.mjolnir.init;

import com.mjolnir.mjolnir.MjolnirMod;
import com.mjolnir.mjolnir.entity.MjolnirProjectileEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MjolnirMod.MOD_ID);

    public static final RegistryObject<EntityType<MjolnirProjectileEntity>> MJOLNIR_PROJECTILE = ENTITIES.register(
            "mjolnir_projectile",
            () -> EntityType.Builder.<MjolnirProjectileEntity>of(MjolnirProjectileEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("mjolnir_projectile")
    );
}
