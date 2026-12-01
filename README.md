# BoostCore 0.6.0

A client-side Fabric mod for Minecraft 1.21.11.

## Controls
- `O` — open BoostCore
- `F8` — toggle FPS HUD

## FPS / video optimizer
- FPS counter and frame time HUD
- FPS cap cycle: 60 / 120 / 165 / 240 / Unlimited
- Particles: All / Decreased / Minimal
- Clouds: Off / Fast / Fancy
- Ambient occlusion, entity shadows and vignette toggles
- View and simulation distance controls
- Balanced and Max-FPS presets

## All 11 item optimizer modules
Each module has its own persistent toggle:
- Crystal
- Pearl
- Windcharge
- Cobweb
- Mace
- Eat / Food
- Golden Apple
- Sword
- Anchor
- Totem
- Spear

When an enabled item is held (or food is in use), the mod reduces nearby ambient client particles by its configured visual filter. This is a local rendering optimisation only. It does not shorten use durations, accelerate attacks, alter item switching, change server timing, change hit registration, or bypass inventory rules.

## Totem customizer
- Totem pop visuals can be toggled.
- Particle amount: 0–200%.
- Particle size: 25–200%.

Settings are saved to `config/boostcore.properties`.

## Build
Requires Java 21.

```sh
gradle build --no-daemon
```

The remapped JAR is written to `build/libs/boostcore-0.6.0.jar`. GitHub Actions builds it automatically on pushes to `main`.

## Scope
BoostCore includes client-side visual and performance controls only.


Build revision: 0.6.0 (all eleven item modules).
