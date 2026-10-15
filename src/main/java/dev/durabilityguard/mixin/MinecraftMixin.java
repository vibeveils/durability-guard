package dev.durabilityguard.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.durabilityguard.Durability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/**
 * Safety lock, functional half: stops left-click (attack / mine) and right-click (use) while the
 * relevant held item is locked. Works client-side, so it also works on servers without the mod.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    private LocalPlayer durabilityguard$player() {
        return ((Minecraft) (Object) this).player;
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void durabilityguard$blockAttack(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = durabilityguard$player();
        if (player != null && Durability.isLocked(player.getMainHandItem())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void durabilityguard$blockMining(boolean down, CallbackInfo ci) {
        LocalPlayer player = durabilityguard$player();
        if (player != null && Durability.isLocked(player.getMainHandItem())) {
            ci.cancel();
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void durabilityguard$blockUse(CallbackInfo ci) {
        LocalPlayer player = durabilityguard$player();
        if (player == null) return;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        // A locked main-hand item blocks right-click entirely. A locked off-hand item (e.g. a shield)
        // blocks it too, unless you're holding a block to place in the main hand.
        boolean mainLocked = Durability.isLocked(main);
        boolean offLocked = Durability.isLocked(off) && !(main.getItem() instanceof BlockItem);
        if (mainLocked || offLocked) {
            ci.cancel();
        }
    }
}
