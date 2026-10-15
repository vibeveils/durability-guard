package dev.durabilityguard.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.durabilityguard.Durability;
import dev.durabilityguard.config.GuardConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/**
 * Tints any item slot red (hotbar, inventory, containers, armour slots) when the item is nearly broken.
 * itemDecorations runs straight after the item itself is drawn, so the tint lands on top of the icon
 * and underneath the durability bar and stack count.
 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    @Inject(
        method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
        at = @At("HEAD")
    )
    private void durabilityguard$tintSlot(Font font, ItemStack stack, int x, int y, String countText, CallbackInfo ci) {
        if (!GuardConfig.get().highlightSlots || !Durability.isWarned(stack)) return;

        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) (Object) this;
        boolean locked = Durability.isLocked(stack);

        graphics.fill(x, y, x + 16, y + 16, Durability.red(locked ? 150 : 110));
        graphics.outline(x - 1, y - 1, 18, 18, Durability.red(255));
    }
}
