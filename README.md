# Durability Guard (Fabric, Minecraft 26.4 and 26.4.1)

Client-side mod that warns you before a tool, weapon or armour piece breaks.

## What it does

- **Red slots** – any nearly-broken item is tinted and outlined red wherever it is drawn: hotbar, inventory, chests, armour slots. The tint pulses (optional).
- **Red in hand** – in first person the held item gets a red tint, and a red glow rises from the corner of the screen on that hand's side.
- **Warning text and sound** – a line above the hotbar ("Diamond Pickaxe is about to break: 12 uses left (1%)") and a low note when an item you are using drops into the warning zone.
- **Armour panel** – worn armour that is about to break is shown, highlighted, beside the hotbar.
- **Safety lock (off by default)** – once an item falls to its own, lower threshold it drops down in your hand and left/right-click with it is blocked. It unlocks as soon as it is repaired above that level. Bind *Allow locked item* in Controls if you need to override the lock for a last few uses.

## Options

Open from **Mod Menu** (Config button) or bind *Open Durability Guard options* in Controls.

| Tab | Settings |
|---|---|
| Warnings | Master on/off, named items only, warn at ≤ X % and/or ≤ N uses left (0 = off), and on/off for each kind of highlight, pulsing and sound |
| Lock | Safety lock on/off, lock at ≤ X % and/or ≤ N uses left |
| Tools | Tick which types to watch: swords, pickaxes, axes, shovels, hoes, spears, maces, tridents, bows, crossbows, shears, fishing rods, flint and steel, brushes, shields, other |
| Armour | Tick which types to watch: helmets, chestplates, leggings, boots, elytra, other |
| Materials | Tick which materials to watch: wood, stone, copper, iron, gold, diamond, netherite, leather, chainmail, turtle shell, other / modded |

Settings are saved to `config/durabilityguard.json`. Type and material filters apply to both the warning and the lock.

## Building

Requires **JDK 25**.

```
./gradlew build
```

The mod jar is written to `build/libs/durability-guard-1.1.0+26.4.1.jar`. Put it in `.minecraft/mods` together with Fabric API (Fabric Loader 0.20.1+). Mod Menu is optional.

To test in a dev client: `./gradlew runClient`.

### Building on GitHub

`.github/workflows/build.yml` builds the mod with JDK 25 on GitHub Actions:

- **Every push and pull request:** builds the jar and attaches it to the run. Open the **Actions** tab, pick the run, and download **durability-guard** under *Artifacts*.
- **Tags starting with `v`:** also creates a GitHub Release with the jar attached, e.g.
  ```
  git tag v1.0.0
  git push origin v1.0.0
  ```
- You can also start a build by hand from **Actions → Build → Run workflow**.

Versions are set in `gradle.properties`; check https://fabricmc.net/develop for newer Loader / Fabric API / Loom versions.

## How it hooks in

| File | Purpose |
|---|---|
| `mixin/GuiGraphicsExtractorMixin` | Red tint/outline in every item slot (`GuiGraphicsExtractor#itemDecorations`) |
| `mixin/FirstPersonHandsAndItemsRendererMixin` | Red "hurt" overlay on the first-person item model |
| `mixin/FirstPersonHandsAndItemsMixin` | Lowers a locked item in first person |
| `mixin/MinecraftMixin` | Cancels `startAttack`, `continueAttack` and `startUseItem` while locked |
| `WarningHud` | Corner glow, warning text and armour panel (Fabric `HudElementRegistry`) |
| `screen/GuardConfigScreen` | Options screen built from vanilla widgets (no Cloth Config / YACL needed) |
