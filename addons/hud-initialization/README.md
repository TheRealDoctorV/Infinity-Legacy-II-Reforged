# HUD Initialization

Fixes when Brandon’s Core initializes its client HUD so its display can initialize with the rest of the pack.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-hud-init-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Brandon’s Core](https://www.curseforge.com/minecraft/mc-mods/brandons-core) | `[3.2.1.309]` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `hud-initialization`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
