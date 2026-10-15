package dev.durabilityguard.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

import dev.durabilityguard.Durability;
import dev.durabilityguard.config.GuardConfig;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;

/**
 * Tints the held item model red in first person by giving it the same "hurt" overlay that mobs
 * flash when damaged. Pairs with the screen-edge glow drawn by {@link dev.durabilityguard.WarningHud}.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
    @ModifyArg(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
        ),
        index = 3,
        require = 0
    )
    private int durabilityguard$redOverlay(int overlayCoords, @Local(argsOnly = true) ItemStack itemStack) {
        if (GuardConfig.get().highlightInHand && Durability.isWarned(itemStack)) {
            return OverlayTexture.pack(OverlayTexture.u(0.0f), OverlayTexture.v(true));
        }
        return overlayCoords;
    }
}
