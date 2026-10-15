package dev.durabilityguard.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

import dev.durabilityguard.Durability;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;

/**
 * Safety lock, visual half: drops a locked item down in first person, the same way vanilla lowers
 * an item while switching to it. Each tick vanilla does
 * {@code height += clamp(target - height, -0.4, 0.4)}; we swap in our own target.
 */
@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin {
    /** 1.0 is fully raised, 0.0 is fully off-screen. */
    private static final float LOCKED_HEIGHT = 0.3f;

    @Shadow
    private float mainHandHeight;

    @Shadow
    private float offHandHeight;

    @ModifyArg(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 2),
        index = 0,
        require = 0
    )
    private float durabilityguard$lowerMainHand(float delta, @Local(argsOnly = true) LocalPlayer player) {
        if (!Durability.isLocked(player.getMainHandItem())) return delta;
        return LOCKED_HEIGHT - mainHandHeight;
    }

    @ModifyArg(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 3),
        index = 0,
        require = 0
    )
    private float durabilityguard$lowerOffHand(float delta, @Local(argsOnly = true) LocalPlayer player) {
        if (!Durability.isLocked(player.getOffhandItem())) return delta;
        return LOCKED_HEIGHT - offHandHeight;
    }
}
