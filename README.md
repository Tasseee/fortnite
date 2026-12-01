# BoostCore 1.0.0

**Client-side Fabric mod for Minecraft 1.21.11 / Java 21.** BoostCore provides a configurable performance HUD, graphics profiles, non-combat item status information, and a read-only inventory preview.

> This version intentionally focuses on performance, inventory and status information. It does not automate combat, manipulate packets, or bypass server-controlled behavior.

## Included features

### Performance and HUD
- FPS display and frame-time display in milliseconds.
- Multiplayer ping from the local player entry supplied by the connected server. When there is no real value (including integrated singleplayer), the HUD shows `--`.
- VSync, FPS cap, render distance, simulation distance, entity shadows, ambient occlusion and clouds.
- `BALANCED`, `LOW_LATENCY` and `MAX_FPS` profiles. Low latency disables VSync and reduces selected local rendering options; the actual result depends on hardware, drivers and display.
- Configurable HUD position presets, scale, transparency and accent color.

### Item and inventory status
- Detects the vanilla eating animation and tracks elapsed local game ticks.
- Detects regular and enchanted golden apples, shows the available stack count, and displays `GAP READY` / `GAP EATING`.
- Shows Ender Pearl count and the remaining fraction from the client's vanilla cooldown manager.
- Shows whether a Totem of Undying is in the offhand and can warn when it is absent.
- Read-only inventory overlay with real item icons and stack counts. Toggle with `I`; it can optionally appear while eating.

## Controls

| Key | Action |
| --- | --- |
| Right Shift | Open BoostCore menu |
| I | Toggle read-only inventory preview |

Both controls are registered as Minecraft keybindings and can be rebound in the Controls menu.

## Configuration

Settings are saved to `.minecraft/config/boostcore.properties`. Invalid or out-of-range values fall back to safe defaults. BoostCore does not send extra network packets and does not change server-side rules or cooldowns.

## Build

Requirements: JDK 21, Gradle 9.2.1 or compatible Gradle 9.x, and internet access for the first dependency download.

```sh
gradle build --no-daemon
```

The remapped JAR is expected at `build/libs/boostcore-1.0.0.jar`.

GitHub Actions runs the same build on pushes, pull requests and manual dispatch, then uploads the exact versioned JAR path as an artifact.

## Project metadata

- Mod ID: `boostcore`
- Entrypoint: `dev.boostcore.BoostCoreClient`
- Client-only mod
- Fabric Loom with split common/client source sets
- Official Mojang mappings for Minecraft 1.21.11
- Java 21
