# Reforged Display

Extends the client integration with TaCZ Wall Display. Adjusts display poses and model framing and adds scope, reticle, and thermal rendering fixes for supported models and entities.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.4** as `reforged-display-1.0.4.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ Wall Display](https://www.curseforge.com/minecraft/mc-mods/tacz-addonwall-displayed-guns-with-high-fps) | `[0.6.35]` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `display`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
