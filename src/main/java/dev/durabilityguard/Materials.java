package dev.durabilityguard;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Works out which material an item is made of from its id (e.g. "diamond_pickaxe" -> "diamond").
 * Anything that doesn't start with a known material is grouped under "other", which covers
 * single-material items such as bows, shields and elytra as well as most modded materials.
 */
public final class Materials {
    public static final String OTHER = "other";

    public static final List<String> KNOWN = List.of(
        "wooden", "stone", "copper", "iron", "golden", "diamond", "netherite",
        "leather", "chainmail", "turtle", OTHER
    );

    private Materials() {
    }

    public static String of(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        for (String material : KNOWN) {
            if (!material.equals(OTHER) && path.startsWith(material + "_")) return material;
        }
        return OTHER;
    }

    public static Component displayName(String material) {
        return Component.translatable("durabilityguard.material." + material);
    }
}
