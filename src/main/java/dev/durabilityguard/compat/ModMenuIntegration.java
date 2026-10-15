package dev.durabilityguard.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import dev.durabilityguard.screen.GuardConfigScreen;

/** Adds the "Config" button for Durability Guard in Mod Menu (only loaded when Mod Menu is installed). */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return GuardConfigScreen::new;
    }
}
