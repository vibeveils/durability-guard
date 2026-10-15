package dev.durabilityguard;

import dev.durabilityguard.config.GuardConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * Decides whether a stack should be warned about or locked.
 */
public final class Durability {
    private Durability() {
    }

    public static int remainingUses(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    public static float remainingFraction(ItemStack stack) {
        int max = stack.getMaxDamage();
        return max <= 0 ? 1f : (float) remainingUses(stack) / max;
    }

    /** True if this stack is covered by the mod at all (damageable and not filtered out). */
    public static boolean isTracked(ItemStack stack) {
        GuardConfig config = GuardConfig.get();
        if (!config.enabled || stack.isEmpty() || !stack.isDamageableItem()) return false;
        if (config.onlyNamedItems && !stack.has(DataComponents.CUSTOM_NAME)) return false;
        if (config.disabledCategories.contains(ItemCategory.of(stack).key())) return false;
        return !config.disabledMaterials.contains(Materials.of(stack));
    }

    public static boolean isWarned(ItemStack stack) {
        GuardConfig config = GuardConfig.get();
        return isTracked(stack) && isBelow(stack, config.warnPercent, config.warnUses);
    }

    /** The safety lock: the item is lowered and can't be used until repaired above the threshold. */
    public static boolean isLocked(ItemStack stack) {
        GuardConfig config = GuardConfig.get();
        return config.lockEnabled
            && !DurabilityGuardClient.isLockOverridden()
            && isTracked(stack)
            && isBelow(stack, config.lockPercent, config.lockUses);
    }

    private static boolean isBelow(ItemStack stack, int percent, int uses) {
        int remaining = remainingUses(stack);
        boolean byPercent = percent > 0 && remaining * 100 <= percent * stack.getMaxDamage();
        boolean byUses = uses > 0 && remaining <= uses;
        return byPercent || byUses;
    }

    /** 0..1 pulsing value used to animate the red highlight. */
    public static float pulse() {
        if (!GuardConfig.get().pulse) return 1f;
        double t = (System.currentTimeMillis() % 1200L) / 1200.0;
        return (float) (0.65 + 0.35 * Math.sin(t * Math.PI * 2));
    }

    /** ARGB red with the given base alpha (0..255), scaled by the pulse. */
    public static int red(int baseAlpha) {
        int alpha = Math.round(baseAlpha * pulse());
        return (Math.max(0, Math.min(255, alpha)) << 24) | 0xFF2020;
    }
}
