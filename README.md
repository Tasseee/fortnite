# BoostCore 0.5.0

A client-side Fabric mod for Minecraft 1.21.11.

## Controls
- `O` — open BoostCore
- `F8` — toggle FPS HUD

## FPS / video
- FPS counter and frame time
- FPS limit presets
- Particles, clouds, ambient occlusion and entity-shadow toggles
- View and simulation distance controls
- Balanced and Max-FPS presets

## Item visual optimizers
The **Item Visuals** tab contains independent switches for:
- Pearl
- Windcharge
- Cobweb
- Eating / food
- Golden Apple
- Totem pop

When a corresponding utility item is held (or food is actively being eaten), enabled modules thin nearby non-critical client particles to reduce visual load. This is a local visual effect: it does not speed up item use, change server timing, alter hit registration, or bypass inventory rules.

### Totem pop customizer
- Pop particles can be enabled or disabled.
- Particle amount: 0–200%.
- Particle size: 25–200%.

Settings are saved to `config/boostcore.properties`.

## Build
Requires Java 21.

```sh
gradle build --no-daemon
```

The remapped JAR is written to `build/libs/boostcore-0.5.0.jar`. GitHub Actions builds it automatically on pushes to `main`.

## Scope
BoostCore includes client-side visual and performance controls only. It does not automate combat, accelerate attacks or bypass server-side checks.
