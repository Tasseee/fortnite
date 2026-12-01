# BoostCore 0.7.0

A client-side Fabric mod for Minecraft 1.21.11.

## Controls
- `O` — open BoostCore
- `F8` — toggle FPS HUD

## FPS / video optimizer
- FPS counter and frame-time HUD
- Optional ping HUD using the latency value reported by the connected server
- FPS cap cycle: 60 / 120 / 165 / 240 / 260
- Particles: All / Decreased / Minimal
- Clouds: Off / Fast / Fancy
- Ambient occlusion, entity shadows and vignette toggles
- View and simulation distance controls
- Balanced, Max-FPS and Low-Latency profiles
- Low-Latency profile disables VSync and lowers selected graphics settings

The ping display is the server-reported latency indicator, not a way to create 0 ping. Actual network latency depends on the connection and server. The Low-Latency profile changes local client settings only; the result depends on the PC, display and server.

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

The remapped JAR is written to `build/libs/boostcore-0.7.0.jar`. GitHub Actions builds it automatically on pushes to `main`.

## Scope
BoostCore includes client-side visual and performance controls only.


Build revision: 0.7.0 (ping HUD and low-latency client profile).
