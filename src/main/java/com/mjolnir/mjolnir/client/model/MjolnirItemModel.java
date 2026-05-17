package com.mjolnir.mjolnir.client.model;

import com.mjolnir.mjolnir.MjolnirMod;
import com.mjolnir.mjolnir.item.MjolnirItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MjolnirItemModel extends GeoModel<MjolnirItem> {
    @Override
    public ResourceLocation getModelResource(MjolnirItem animatable) {
        return new ResourceLocation(MjolnirMod.MOD_ID, "geo/mjolnir_item.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MjolnirItem animatable) {
        return new ResourceLocation(MjolnirMod.MOD_ID, "textures/item/mjolnir.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MjolnirItem animatable) {
        return new ResourceLocation(MjolnirMod.MOD_ID, "animations/mjolnir_item.animation.json");
    }
}
