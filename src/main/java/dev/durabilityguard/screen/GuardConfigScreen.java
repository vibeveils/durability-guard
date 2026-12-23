package dev.durabilityguard.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import dev.durabilityguard.ItemCategory;
import dev.durabilityguard.Materials;
import dev.durabilityguard.config.GuardConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Options screen (vanilla widgets only), reachable from Mod Menu or a keybind.
 */
public class GuardConfigScreen extends OptionsMenu<GuardConfig> {
    public GuardConfigScreen(Screen parent) {
        super(parent, Component.translatable("durabilityguard.config.title"), GuardConfig.get(), new GuardConfig());
    }

    @Override
    protected void addPages() {
        GuardConfig c = config;
        page(page("general"))
            .toggle(name("enabled"), tip("enabled"), o -> o.enabled, (o, v) -> o.enabled = v)
            .needs(() -> c.enabled)
            .toggle(name("only_named"), tip("only_named"), o -> o.onlyNamedItems, (o, v) -> o.onlyNamedItems = v)
            .section(section("when"))
            .needs(() -> c.enabled)
            .slider(name("warn_percent"), tip("warn_percent"), percents(), percent(), o -> o.warnPercent, (o, v) -> o.warnPercent = v)
            .needs(() -> c.enabled)
            .slider(name("warn_uses"), tip("warn_uses"), uses(), count(), o -> o.warnUses, (o, v) -> o.warnUses = v)
            .section(section("how"))
            .needs(() -> c.enabled)
            .toggle(name("highlight_slots"), tip("highlight_slots"), o -> o.highlightSlots, (o, v) -> o.highlightSlots = v)
            .needs(() -> c.enabled)
            .toggle(name("highlight_hand"), tip("highlight_hand"), o -> o.highlightInHand, (o, v) -> o.highlightInHand = v)
            .needs(() -> c.enabled)
            .toggle(name("armour_panel"), tip("armour_panel"), o -> o.showArmourPanel, (o, v) -> o.showArmourPanel = v)
            .needs(() -> c.enabled)
            .toggle(name("pulse"), tip("pulse"), o -> o.pulse, (o, v) -> o.pulse = v)
            .needs(() -> c.enabled)
            .toggle(name("held_text"), tip("held_text"), o -> o.showHeldText, (o, v) -> o.showHeldText = v)
            .needs(() -> c.enabled)
            .toggle(name("sound"), tip("sound"), o -> o.playSound, (o, v) -> o.playSound = v);

        page(page("lock"))
            .full().toggle(name("lock_enabled"), tip("lock_enabled"), o -> o.lockEnabled, (o, v) -> o.lockEnabled = v)
            .needs(() -> c.lockEnabled)
            .slider(name("lock_percent"), tip("lock_percent"), percents(), percent(), o -> o.lockPercent, (o, v) -> o.lockPercent = v)
            .needs(() -> c.lockEnabled)
            .slider(name("lock_uses"), tip("lock_uses"), uses(), count(), o -> o.lockUses, (o, v) -> o.lockUses = v)
            .text(Component.translatable("durabilityguard.lock.help"));

        page(page("tools")).checkboxes(name("all"), name("none"), categories(ItemCategory.Group.TOOL));
        page(page("armour")).checkboxes(name("all"), name("none"), categories(ItemCategory.Group.ARMOUR));
        List<Check> materials = new ArrayList<>();
        for (String material : Materials.KNOWN) {
            materials.add(notIn(config.disabledMaterials, Materials.displayName(material), material));
        }
        page(page("materials")).checkboxes(name("all"), name("none"), materials);
    }

    @Override
    protected void save() {
        GuardConfig.save();
    }

    private List<Check> categories(ItemCategory.Group group) {
        List<Check> checks = new ArrayList<>();
        for (ItemCategory category : ItemCategory.values()) {
            if (category.group == group) checks.add(notIn(config.disabledCategories, category.displayName(), category.key()));
        }
        return checks;
    }

    /** Ticked when {@code key} is NOT in the "disabled" set. */
    private static Check notIn(Set<String> disabled, Component label, String key) {
        return new Check(label, () -> !disabled.contains(key), on -> {
            if (on) disabled.remove(key);
            else disabled.add(key);
        });
    }

    private static List<Integer> percents() {
        List<Integer> values = range(0, 30, 1);
        values.addAll(range(35, 100, 5));
        return values;
    }

    /** Single uses at first, then ever bigger steps. */
    private static List<Integer> uses() {
        List<Integer> values = range(0, 20, 1);
        values.addAll(range(25, 100, 5));
        values.addAll(range(125, 500, 25));
        values.addAll(range(600, 2000, 100));
        return values;
    }

    private static Function<Integer, Component> percent() {
        return v -> v == 0 ? CommonComponents.OPTION_OFF : Component.literal(v + "%");
    }

    private static Function<Integer, Component> count() {
        return v -> v == 0 ? CommonComponents.OPTION_OFF : Component.literal(Integer.toString(v));
    }

    private static Component page(String key) {
        return Component.translatable("durabilityguard.page." + key);
    }

    private static Component section(String key) {
        return Component.translatable("durabilityguard.section." + key);
    }

    private static Component name(String key) {
        return Component.translatable("durabilityguard.option." + key);
    }

    private static Component tip(String key) {
        return Component.translatable("durabilityguard.option." + key + ".tooltip");
    }
}
