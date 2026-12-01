# BoostCore 0.9.0

A client-side Fabric mod for Minecraft 1.21.11.

## Controls
- `O` — open BoostCore
- `F8` — toggle the BoostCore FPS / food HUD
- `I` — show or hide the read-only inventory peek (rebindable in Controls)

## FPS / video optimizer
- FPS counter and frame-time HUD
- Optional ping HUD using the latency value reported by the connected server
- FPS cap cycle: 60 / 120 / 165 / 240 / 260
- Particles: All / Decreased / Minimal
- Clouds: Off / Fast / Fancy
- Ambient occlusion, entity shadows and vignette toggles
- View and simulation distance controls
- Balanced, Max-FPS and Low-Latency profiles

The ping display is the server-reported latency indicator, not a way to create 0 ping. The Low-Latency profile changes local client settings only; the result depends on the PC, display and server.

## Read-only inventory peek
- Displays the player's 36 inventory slots as item icons and stack counts in a HUD panel.
- Toggle with `I`; enable or disable it in the Item Optimizers menu.
- It does not open the normal inventory screen, accept clicks, move items or send inventory actions.
- Since it is a HUD overlay rather than a screen, it does not itself interrupt item use. The game/server still controls whether an active eating action continues.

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

The remapped JAR is written to `build/libs/boostcore-0.9.0.jar`. GitHub Actions builds it automatically on pushes to `main`.

## Scope
BoostCore includes client-side performance and informational HUD controls. It does not automate combat or override server-side rules.


Build revision: 0.9.0 (read-only inventory peek HUD).
