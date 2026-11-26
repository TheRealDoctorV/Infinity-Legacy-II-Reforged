# Attachment Fit

Applies pack-specific attachment placement rules and model offsets in TaCZ. Includes alignment fixes for selected handguards and shields.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.1.0** as `reforged-attachment-fit-1.1.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0,1.3.0)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `attachment-fit`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
