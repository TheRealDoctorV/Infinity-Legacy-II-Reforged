# Additions Integration

Integrates modified sight switching, canted sights and mounted lasers with TaCZ Additions. It also adjusts related sprint and weapon animations.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.1** as `reforged-additions-1.0.1.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ Additions](https://www.curseforge.com/minecraft/mc-mods/tacz-additions) | `[1.3.7,1.3.8)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `additions-integration`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
