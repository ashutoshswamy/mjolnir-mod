package com.mjolnir.mjolnir.item;

import com.mjolnir.mjolnir.ability.AbilityManager;
import com.mjolnir.mjolnir.ability.AbilityType;
import com.mjolnir.mjolnir.client.render.MjolnirItemRenderer;
import com.mjolnir.mjolnir.util.PlayerMjolnirData;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class MjolnirItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MjolnirItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        boolean thrown = PlayerMjolnirData.get(serverPlayer).getBoolean(PlayerMjolnirData.THROWN);
        boolean success;
        if (thrown) {
            success = AbilityManager.tryActivate(serverPlayer, AbilityType.RECALL);
        } else if (player.isCrouching()) {
            success = AbilityManager.tryActivate(serverPlayer, AbilityType.GROUND_SLAM);
        } else {
            success = AbilityManager.throwHammer(serverPlayer, stack);
        }
        return success ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "item_idle", 0, state -> {
            state.setAnimation(RawAnimation.begin().thenLoop("animation.mjolnir.idle"));
            return software.bernie.geckolib.core.object.PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MjolnirItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new MjolnirItemRenderer();
                }
                return renderer;
            }
        });
    }
}
