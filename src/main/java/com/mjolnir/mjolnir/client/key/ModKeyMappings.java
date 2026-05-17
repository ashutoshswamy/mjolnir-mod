package com.mjolnir.mjolnir.client.key;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ModKeyMappings {
    public static final String CATEGORY = "key.categories.mjolnir";
    public static final KeyMapping LIGHTNING = new KeyMapping("key.mjolnir.lightning", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping GROUND_SLAM = new KeyMapping("key.mjolnir.ground_slam", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping FLIGHT = new KeyMapping("key.mjolnir.flight", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, CATEGORY);
    public static final KeyMapping THUNDER_MODE = new KeyMapping("key.mjolnir.thunder_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping RECALL = new KeyMapping("key.mjolnir.recall", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);

    private ModKeyMappings() {
    }
}
