package com.mjolnir.mjolnir.client.render;

import com.mjolnir.mjolnir.client.model.MjolnirItemModel;
import com.mjolnir.mjolnir.item.MjolnirItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class MjolnirItemRenderer extends GeoItemRenderer<MjolnirItem> {
    public MjolnirItemRenderer() {
        super(new MjolnirItemModel());
    }
}
