package dev.durabilityguard.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import dev.durabilityguard.ItemCategory;
import dev.durabilityguard.Materials;
import dev.durabilityguard.config.GuardConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Dependency-free options screen (vanilla widgets only), reachable from Mod Menu or a keybind.
 */
public class GuardConfigScreen extends Screen {
    private enum Page {
        GENERAL, LOCK, TOOLS, ARMOUR, MATERIALS;

        Component title() {
            return Component.translatable("durabilityguard.page." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    private record Label(Supplier<Component> text, int x, int y, int colour, boolean centred) {
    }

    private static final int ROW = 22;
    private static final int TOP = 58;

    private final Screen parent;
    private final GuardConfig config = GuardConfig.get();
    private final List<Label> labels = new ArrayList<>();
    private Page page = Page.GENERAL;

    public GuardConfigScreen(Screen parent) {
        super(Component.translatable("durabilityguard.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        labels.clear();

        // Tabs
        Page[] pages = Page.values();
        int tabWidth = Math.min(80, (width - 20) / pages.length - 4);
        int tabX = width / 2 - (pages.length * (tabWidth + 4) - 4) / 2;
        for (Page p : pages) {
            Button tab = Button.builder(p.title(), b -> {
                page = p;
                rebuildWidgets();
            }).bounds(tabX, 28, tabWidth, 20).build();
            tab.active = p != page;
            addRenderableWidget(tab);
            tabX += tabWidth + 4;
        }

        switch (page) {
            case GENERAL -> buildGeneral();
            case LOCK -> buildLock();
            case TOOLS -> buildCategories(ItemCategory.Group.TOOL);
            case ARMOUR -> buildCategories(ItemCategory.Group.ARMOUR);
            case MATERIALS -> buildMaterials();
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
            .bounds(width / 2 - 100, height - 26, 200, 20).build());
    }

    // ---------------------------------------------------------------- pages

    private void buildGeneral() {
        int y = TOP;
        y = numberRow(y, "durabilityguard.option.warn_percent", () -> config.warnPercent, v -> config.warnPercent = v, 0, 100, "%");
        y = numberRow(y, "durabilityguard.option.warn_uses", () -> config.warnUses, v -> config.warnUses = v, 0, 10000, "");

        List<Toggle> toggles = List.of(
            Toggle.of("durabilityguard.option.enabled", () -> config.enabled, v -> config.enabled = v),
            Toggle.of("durabilityguard.option.only_named", () -> config.onlyNamedItems, v -> config.onlyNamedItems = v),
            Toggle.of("durabilityguard.option.highlight_slots", () -> config.highlightSlots, v -> config.highlightSlots = v),
            Toggle.of("durabilityguard.option.highlight_hand", () -> config.highlightInHand, v -> config.highlightInHand = v),
            Toggle.of("durabilityguard.option.armour_panel", () -> config.showArmourPanel, v -> config.showArmourPanel = v),
            Toggle.of("durabilityguard.option.held_text", () -> config.showHeldText, v -> config.showHeldText = v),
            Toggle.of("durabilityguard.option.pulse", () -> config.pulse, v -> config.pulse = v),
            Toggle.of("durabilityguard.option.sound", () -> config.playSound, v -> config.playSound = v)
        );
        grid(y + 4, toggles);
    }

    private void buildLock() {
        int y = TOP;
        grid(y, List.of(Toggle.of("durabilityguard.option.lock_enabled", () -> config.lockEnabled, v -> config.lockEnabled = v)));
        y += ROW + 4;
        y = numberRow(y, "durabilityguard.option.lock_percent", () -> config.lockPercent, v -> config.lockPercent = v, 0, 100, "%");
        y = numberRow(y, "durabilityguard.option.lock_uses", () -> config.lockUses, v -> config.lockUses = v, 0, 10000, "");

        y += 6;
        for (int i = 1; i <= 3; i++) {
            final int lineY = y;
            Component line = Component.translatable("durabilityguard.lock.help" + i);
            labels.add(new Label(() -> line, width / 2, lineY, 0xFFA0A0A0, true));
            y += 12;
        }
    }

    private void buildCategories(ItemCategory.Group group) {
        List<Toggle> toggles = new ArrayList<>();
        for (ItemCategory category : ItemCategory.values()) {
            if (category.group != group) continue;
            toggles.add(setToggle(category.displayName(), config.disabledCategories, category.key()));
        }
        allButtons(toggles);
        grid(TOP + ROW + 4, toggles);
    }

    private void buildMaterials() {
        List<Toggle> toggles = new ArrayList<>();
        for (String material : Materials.KNOWN) {
            toggles.add(setToggle(Materials.displayName(material), config.disabledMaterials, material));
        }
        allButtons(toggles);
        grid(TOP + ROW + 4, toggles);
    }

    // ---------------------------------------------------------------- widgets

    private record Toggle(Component label, BooleanSupplier get, Consumer<Boolean> set) {
        static Toggle of(String key, BooleanSupplier get, Consumer<Boolean> set) {
            return new Toggle(Component.translatable(key), get, set);
        }
    }

    /** A toggle that is ON when {@code key} is NOT in the "disabled" set. */
    private static Toggle setToggle(Component label, Set<String> disabled, String key) {
        return new Toggle(label, () -> !disabled.contains(key), on -> {
            if (on) disabled.remove(key);
            else disabled.add(key);
        });
    }

    private static Component toggleText(Toggle toggle) {
        boolean on = toggle.get().getAsBoolean();
        return Component.empty().append(toggle.label()).append(": ")
            .append(on ? CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN)
                       : CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED));
    }

    /** Lays toggles out in as many columns as needed to fit the screen height. */
    private void grid(int startY, List<Toggle> toggles) {
        int availableRows = Math.max(1, (height - 34 - startY) / ROW);
        int columns = Math.min(4, Math.max(toggles.size() > 4 ? 2 : 1, (toggles.size() + availableRows - 1) / availableRows));
        int buttonWidth = Math.min(150, (width - 20) / columns - 4);
        int left = width / 2 - (columns * (buttonWidth + 4) - 4) / 2;

        for (int i = 0; i < toggles.size(); i++) {
            Toggle toggle = toggles.get(i);
            int x = left + (i % columns) * (buttonWidth + 4);
            int y = startY + (i / columns) * ROW;
            addRenderableWidget(Button.builder(toggleText(toggle), b -> {
                toggle.set().accept(!toggle.get().getAsBoolean());
                b.setMessage(toggleText(toggle));
            }).bounds(x, y, buttonWidth, 20).build());
        }
    }

    private void allButtons(List<Toggle> toggles) {
        addRenderableWidget(Button.builder(Component.translatable("durabilityguard.config.all_on"), b -> {
            toggles.forEach(t -> t.set().accept(true));
            rebuildWidgets();
        }).bounds(width / 2 - 104, TOP, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("durabilityguard.config.all_off"), b -> {
            toggles.forEach(t -> t.set().accept(false));
            rebuildWidgets();
        }).bounds(width / 2 + 4, TOP, 100, 20).build());
    }

    /** "Label   [-10] [-1]  value  [+1] [+10]" */
    private int numberRow(int y, String key, IntSupplier get, IntConsumer set, int min, int max, String suffix) {
        int centre = width / 2 + 60;
        labels.add(new Label(() -> Component.translatable(key), width / 2 - 155, y + 6, 0xFFFFFFFF, false));
        labels.add(new Label(() -> {
            int value = get.getAsInt();
            return value == 0 ? Component.translatable("durabilityguard.config.off").withStyle(ChatFormatting.GRAY)
                              : Component.literal(value + suffix);
        }, centre, y + 6, 0xFFFFFF55, true));

        int[] steps = {-10, -1, 1, 10};
        int[] offsets = {-95, -65, 35, 65};
        for (int i = 0; i < steps.length; i++) {
            int step = steps[i];
            String text = (step > 0 ? "+" : "") + step;
            addRenderableWidget(Button.builder(Component.literal(text), b ->
                set.accept(Math.max(min, Math.min(max, get.getAsInt() + step)))
            ).bounds(centre + offsets[i], y, 30, 20).build());
        }
        return y + ROW;
    }

    // ---------------------------------------------------------------- screen

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        for (Label label : labels) {
            Component text = label.text().get();
            if (label.centred()) {
                graphics.centeredText(font, text, label.x(), label.y(), label.colour());
            } else {
                graphics.text(font, text, label.x(), label.y(), label.colour(), true);
            }
        }
    }

    @Override
    public void onClose() {
        GuardConfig.save();
        minecraft.gui.setScreen(parent);
    }
}
