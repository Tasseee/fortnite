# BoostCore 0.8.0

A client-side Fabric mod for Minecraft 1.21.11.

## Controls
- `O` — open BoostCore
- `F8` — toggle the BoostCore HUD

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

## Item modules
Each item module has a persistent toggle:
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

At present, these toggles select the shared local particle-load filter while the corresponding item is held or used. They do not automate attacks, change server timing, change hit registration, or shorten server-controlled cooldowns.

## Food / Gapple status HUD
- Optional persistent HUD switch in the item settings.
- Shows when a Golden Apple is ready in hand or currently being eaten.
- Shows elapsed local use time while eating.
- Also shows a generic food status for other food items when the Eat module is enabled.

The HUD is informational. It does not keep eating active after the game or server interrupts item use, and it does not force the inventory to stay open during eating.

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

The remapped JAR is written to `build/libs/boostcore-0.8.0.jar`. GitHub Actions builds it automatically on pushes to `main`.

## Scope
BoostCore includes client-side performance and informational HUD controls. It does not automate combat or override server-side rules.


Build revision: 0.8.0 (food/gapple status HUD and artifact path fix).
