# Mango Client

Fresh Fabric client-mod project for Minecraft Java 1.21.11.

## Build
1. Install JDK 21.
2. Open this folder in IntelliJ IDEA or another Gradle IDE.
3. Refresh Gradle.
4. Run `./gradlew build` (Windows: `gradlew.bat build`).
5. Copy `build/libs/mango-client-1.0.0.jar` into `.minecraft/mods` alongside Fabric API.

Right Shift opens the menu.

## Current implementation status
Implemented foundation: module registry, Right Shift menu, tabs, clickable module cards,
active-module HUD, local Fly, Sprint, NoFall, and Fullbright.

The remaining requested modules are registered and visible in the UI but are marked
as prototypes. They are not falsely represented as complete. They need dedicated
Minecraft 1.21.11 mixins/render hooks and testing before they can be called functional.

This project is intended for local single-player worlds.
