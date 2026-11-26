# Placement Help

Adds context-sensitive client placement hints for TaCZ Wall Display.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-placement-hud-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ Wall Display](https://www.curseforge.com/minecraft/mc-mods/tacz-addonwall-displayed-guns-with-high-fps) | `[0.6.35]` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `placement-help`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
