# BoostCore 0.4.0

A client-side Fabric mod for Minecraft 1.21.11 focused on FPS visibility and practical video/performance settings.

## Controls
- `O` — open the BoostCore menu
- `F8` — toggle the FPS HUD

## Features
- Compact dark BoostCore settings screen.
- FPS HUD with sampled FPS and average frame time.
- FPS limit presets: 60 / 120 / 240 / unlimited.
- Graphics controls for particles, clouds, ambient occlusion, entity shadows and vignette.
- View distance and simulation distance controls.
- Balanced and Max-FPS presets.
- All changes use Minecraft's client video options and are saved through the normal options file.

## Compatibility
- Minecraft Java Edition 1.21.11
- Fabric Loader
- Java 21

## Build
The GitHub Actions workflow builds the remapped mod JAR on every push to `main` and on manual workflow dispatch. Download the JAR from the workflow run's **Artifacts** section.

Locally, with Java 21 and Gradle 9.2.1 or newer:

```sh
gradle build
```

The remapped JAR is written to `build/libs/`.

## Scope
BoostCore currently focuses on client-side FPS and graphics controls. It does not change server-side game rules, hit registration, or network behaviour.
