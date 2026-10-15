package dev.durabilityguard;

import java.util.ArrayList;
import java.util.List;

import dev.durabilityguard.config.GuardConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/**
 * HUD layer: red glow on the side of the screen holding a worn-out item, a short status line
 * above the hotbar, and a small panel showing armour pieces that are about to break.
 */
public final class WarningHud {
    private static final EquipmentSlot[] ARMOUR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private WarningHud() {
    }

    public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        GuardConfig config = GuardConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (!config.enabled || player == null) return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        HumanoidArm mainArm = player.getMainArm();

        if (config.highlightInHand && firstPerson) {
            if (Durability.isWarned(main)) glow(graphics, width, height, mainArm == HumanoidArm.RIGHT);
            if (Durability.isWarned(off)) glow(graphics, width, height, mainArm != HumanoidArm.RIGHT);
        }

        if (config.showHeldText) {
            heldText(graphics, minecraft.font, width, height, main, off);
        }

        if (config.showArmourPanel) {
            armourPanel(graphics, minecraft.font, player, width, height);
        }
    }

    /** Soft red glow rising from the bottom corner where that hand's item is drawn. */
    private static void glow(GuiGraphicsExtractor graphics, int width, int height, boolean rightSide) {
        int maxW = (int) (width * 0.38f);
        int maxH = (int) (height * 0.55f);
        int steps = 14;
        for (int i = 0; i < steps; i++) {
            float f = 1f - (float) i / steps;
            int w = Math.max(1, (int) (maxW * f));
            int h = Math.max(1, (int) (maxH * f));
            int x1 = rightSide ? width - w : 0;
            int x2 = rightSide ? width : w;
            graphics.fill(x1, height - h, x2, height, Durability.red(9));
        }
    }

    private static void heldText(GuiGraphicsExtractor graphics, Font font, int width, int height,
                                 ItemStack main, ItemStack off) {
        ItemStack stack = Durability.isWarned(main) ? main : Durability.isWarned(off) ? off : ItemStack.EMPTY;
        if (stack.isEmpty()) return;

        int uses = Durability.remainingUses(stack);
        int percent = Math.round(Durability.remainingFraction(stack) * 100f);

        Component line;
        if (Durability.isLocked(stack)) {
            line = DurabilityGuardClient.isOverrideKeyUnbound()
                ? Component.translatable("durabilityguard.hud.locked_nokey", stack.getHoverName())
                : Component.translatable("durabilityguard.hud.locked", stack.getHoverName(),
                    DurabilityGuardClient.overrideKey().getTranslatedKeyMessage());
        } else if (GuardConfig.get().lockEnabled && DurabilityGuardClient.isLockOverridden()) {
            line = Component.translatable("durabilityguard.hud.overridden", stack.getHoverName(), uses);
        } else {
            line = Component.translatable("durabilityguard.hud.warning", stack.getHoverName(), uses, percent);
        }

        int y = height - 72;
        int x = (width - font.width(line)) / 2;
        graphics.fill(x - 3, y - 2, x + font.width(line) + 3, y + 10, 0x90000000);
        graphics.text(font, line, x, y, 0xFFFF5555, true);
    }

    /** Worn armour pieces that are about to break, drawn to the left of the hotbar/offhand slot. */
    private static void armourPanel(GuiGraphicsExtractor graphics, Font font, LocalPlayer player, int width, int height) {
        List<ItemStack> worn = new ArrayList<>();
        for (EquipmentSlot slot : ARMOUR) {
            ItemStack stack = player.getItemBySlot(slot);
            if (Durability.isWarned(stack)) worn.add(stack);
        }
        if (worn.isEmpty()) return;

        // Leave room for the vanilla offhand slot (29px) to the left of the hotbar.
        int right = width / 2 - 91 - 33;
        int y = height - 19;
        int x = right - worn.size() * 18;
        graphics.fill(x - 2, y - 2, right, y + 18, 0x90000000);
        for (ItemStack stack : worn) {
            graphics.item(stack, x, y);
            graphics.itemDecorations(font, stack, x, y, (String) null);
            x += 18;
        }
    }
}
