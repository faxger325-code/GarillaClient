# Gorilla Client

Client-side visual customization mod for Minecraft Java Edition 1.21.4.

## Development target

- Minecraft: 1.21.4
- Java: 21
- Fabric Loader: 0.16.9
- Fabric API: 0.119.2+1.21.4
- Yarn: 1.21.4+build.8
- Fabric Loom: 1.9.2
- Gradle: 8.12

## Build

Run `gradle build` with JDK 21 and Gradle 8.12 in the build environment.
The distributable mod JAR will be in `build/libs/`.

## Current implementation status

- [x] Fabric client entrypoint and dependency metadata
- [x] Registry containing the 20 selected first-release feature definitions
- [x] Right Shift keybinding
- [x] Initial dark/purple module menu with functional ON/OFF toggles
- [ ] Persistent configuration
- [ ] HUD rendering modules
- [ ] Camera modules
- [ ] Hand and item rendering effects
- [ ] World visual modules and waypoint storage
- [ ] Hit feedback effects
- [ ] In-game verification on Minecraft 1.21.4

The feature registry is currently a menu/configuration foundation. A toggle being present does not mean its rendering or gameplay behavior has been implemented yet.
