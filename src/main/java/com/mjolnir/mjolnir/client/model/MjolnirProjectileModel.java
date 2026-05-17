package com.mjolnir.mjolnir.client.model;

import com.mjolnir.mjolnir.MjolnirMod;
import com.mjolnir.mjolnir.entity.MjolnirProjectileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MjolnirProjectileModel extends GeoModel<MjolnirProjectileEntity> {
    @Override
    public ResourceLocation getModelResource(MjolnirProjectileEntity animatable) {
        return new ResourceLocation(MjolnirMod.MOD_ID, "geo/mjolnir_projectile.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MjolnirProjectileEntity animatable) {
        return new ResourceLocation(MjolnirMod.MOD_ID, "textures/entity/mjolnir_projectile.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MjolnirProjectileEntity animatable) {
        return new ResourceLocation(MjolnirMod.MOD_ID, "animations/mjolnir_projectile.animation.json");
    }
}
