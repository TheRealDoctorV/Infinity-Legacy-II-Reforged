# Compact Mekanism Fix

Restores a configurable steam input on the Compact Industrial Turbine. Water stays on the fluid output configuration, while steam uses the chemical side configuration.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-compact-fix-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Compact Mekanism Machines (Unofficial)](https://www.curseforge.com/minecraft/mc-mods/compact-mekanism-machines-unofficial-edition) | `[0.2.0]` | Yes | Both |
| [Mekanism](https://www.curseforge.com/minecraft/mc-mods/mekanism) | `[10.7.19,10.8)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `compact-mekanism-fix`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
