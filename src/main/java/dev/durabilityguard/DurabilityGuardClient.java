package dev.durabilityguard;

import java.util.EnumMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.InputConstants;

import dev.durabilityguard.config.GuardConfig;
import dev.durabilityguard.screen.GuardConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class DurabilityGuardClient implements ClientModInitializer {
    public static final String MOD_ID = "durabilityguard";
    public static final Logger LOGGER = LoggerFactory.getLogger("Durability Guard");

    private static final EquipmentSlot[] WATCHED = {
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static KeyMapping overrideKey;
    private static KeyMapping configKey;
    private static boolean lockOverridden;

    private final Map<EquipmentSlot, ItemStack> lastStacks = new EnumMap<>(EquipmentSlot.class);
    private final Map<EquipmentSlot, Boolean> lastWarned = new EnumMap<>(EquipmentSlot.class);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean isLockOverridden() {
        return lockOverridden;
    }

    public static KeyMapping overrideKey() {
        return overrideKey;
    }

    public static boolean isOverrideKeyUnbound() {
        return InputConstants.UNKNOWN.equals(KeyMappingHelper.getBoundKeyOf(overrideKey));
    }

    @Override
    public void onInitializeClient() {
        GuardConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        overrideKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.durabilityguard.override", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));
        configKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.durabilityguard.config", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));

        // Draw just above the hotbar layer so the glow sits under the vanilla hotbar.
        HudElementRegistry.attachElementBefore(VanillaHudElements.HOTBAR, id("warnings"), WarningHud::extract);

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
    }

    private void onEndTick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            lockOverridden = false;
            lastStacks.clear();
            lastWarned.clear();
            return;
        }

        while (overrideKey.consumeClick()) {
            lockOverridden = !lockOverridden;
        }
        while (configKey.consumeClick()) {
            minecraft.gui.setScreen(new GuardConfigScreen(null));
        }

        if (!GuardConfig.get().playSound) return;

        boolean newlyWarned = false;
        for (EquipmentSlot slot : WATCHED) {
            ItemStack stack = player.getItemBySlot(slot);
            boolean warned = Durability.isWarned(stack);
            ItemStack previous = lastStacks.get(slot);

            // Only chime when the *same* item drops into the warning zone, not when you just switch to one.
            if (warned && previous != null && previous.getItem() == stack.getItem()
                && !lastWarned.getOrDefault(slot, false)) {
                newlyWarned = true;
            }

            lastStacks.put(slot, stack.copy());
            lastWarned.put(slot, warned);
        }

        if (newlyWarned) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 1.0f));
        }
    }
}
