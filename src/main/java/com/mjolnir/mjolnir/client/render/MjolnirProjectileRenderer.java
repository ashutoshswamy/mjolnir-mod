package com.mjolnir.mjolnir.client.render;

import com.mjolnir.mjolnir.client.model.MjolnirProjectileModel;
import com.mjolnir.mjolnir.entity.MjolnirProjectileEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MjolnirProjectileRenderer extends GeoEntityRenderer<MjolnirProjectileEntity> {
    public MjolnirProjectileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new MjolnirProjectileModel());
    }
}
