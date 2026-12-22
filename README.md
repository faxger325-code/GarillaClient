# Gorilla Client

A client-side visual customization mod for Minecraft Java Edition 1.21.4.

## Target toolchain

- Minecraft: 1.21.4
- Java: 21
- Fabric Loader: 0.16.9
- Fabric API: 0.119.2+1.21.4
- Yarn mappings: 1.21.4+build.8
- Fabric Loom: 1.9.2
- Gradle: 8.12

## Controls

- Right Shift: open/close Gorilla Client menu
- C: hold to zoom (enable the Zoom module first)
- Left Alt: hold to freelook (enable the Freelook module first)
- Menu: toggle modules and add a waypoint at the current position

## Configuration

- Module enabled states: `.minecraft/config/gorilla-client.properties`
- Waypoints: `.minecraft/config/gorilla-waypoints.properties`

## Implemented feature paths

- HUD: FPS, ping, CPS, coordinates, keystrokes, armor, target HUD
- Camera: hold-to-zoom and hold-to-freelook
- Hand rendering: hand scale/position, full-bright hand lighting, animated chroma arm tint
- World rendering: FullBright lightmap override, No Fog, purple block outline
- Feedback: hit particles, hit-color health bar, totem activation particle burst
- Other visuals: lowered fire overlay, client-side fixed noon/clear-weather override
- Waypoints: local persistence and on-screen distance readout

The menu exposes all 20 requested feature switches. Some controls are first-pass visual implementations and still need in-game verification and tuning on a real 1.21.4 client. In particular, rendering mixins must be checked for compatibility with other installed mods and shader/resource-pack setups.

## Build

Use JDK 21 and Gradle 8.12:

```bash
gradle build
```

The remapped distributable JAR is expected under `build/libs/`.

## Validation status

- [x] Fabric metadata and dependency versions selected for 1.21.4
- [x] Gradle settings conflict found in the first CI run and corrected
- [x] Client/common source sets and Mixin refmap configuration
- [x] All 20 module definitions and first-pass implementations added
- [ ] Successful build of the latest commit
- [ ] Launch and runtime smoke test in Minecraft 1.21.4
- [ ] Individual module testing and visual tuning
