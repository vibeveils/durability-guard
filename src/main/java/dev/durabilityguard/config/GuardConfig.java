package dev.durabilityguard.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import dev.durabilityguard.DurabilityGuardClient;
import net.fabricmc.loader.api.FabricLoader;

/**
 * All player-facing settings, stored as config/durabilityguard.json.
 */
public final class GuardConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("durabilityguard.json");

    private static GuardConfig instance = new GuardConfig();

    // --- Master switch -------------------------------------------------------------------
    public boolean enabled = true;

    // --- Warning ---------------------------------------------------------------------------
    /** Warn when the remaining durability is at or below this percentage (0 turns the % check off). */
    public int warnPercent = 10;
    /** Also warn when this many uses or fewer are left (0 turns the uses check off). */
    public int warnUses = 0;
    /** Only warn for items that have been renamed on an anvil. */
    public boolean onlyNamedItems = false;

    public boolean highlightSlots = true;
    public boolean highlightInHand = true;
    public boolean showArmourPanel = true;
    public boolean showHeldText = true;
    public boolean pulse = true;
    public boolean playSound = true;

    // --- Filters ---------------------------------------------------------------------------
    /** {@link dev.durabilityguard.ItemCategory#key()} values that are switched off. */
    public Set<String> disabledCategories = new LinkedHashSet<>();
    /** {@link dev.durabilityguard.Materials} values that are switched off. */
    public Set<String> disabledMaterials = new LinkedHashSet<>();

    // --- Safety lock -----------------------------------------------------------------------
    /** Lower the held item and block using it once it gets this low. */
    public boolean lockEnabled = false;
    public int lockPercent = 3;
    public int lockUses = 3;

    public static GuardConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                GuardConfig loaded = GSON.fromJson(reader, GuardConfig.class);
                if (loaded != null) instance = loaded;
            } catch (IOException | JsonParseException e) {
                DurabilityGuardClient.LOGGER.warn("Couldn't read {}, using defaults", FILE, e);
            }
        }
        instance.sanitise();
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            DurabilityGuardClient.LOGGER.warn("Couldn't save {}", FILE, e);
        }
    }

    private void sanitise() {
        warnPercent = clamp(warnPercent, 0, 100);
        warnUses = clamp(warnUses, 0, 10000);
        lockPercent = clamp(lockPercent, 0, 100);
        lockUses = clamp(lockUses, 0, 10000);
        if (disabledCategories == null) disabledCategories = new LinkedHashSet<>();
        if (disabledMaterials == null) disabledMaterials = new LinkedHashSet<>();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
