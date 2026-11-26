# Ammo Automation

Keeps Create-based casing recycling available for conventional TaCZ cartridges. It filters out cartridges and other ammunition types that have no reusable casing.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-ammo-automation-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Shod’s Create and TaCZ Bridge](https://www.curseforge.com/minecraft/mc-mods/shods-create-and-tacz-bridge) | `[1.1]` | Yes | Both |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0-hotfix]` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

This integration also refers to [Create](https://www.curseforge.com/minecraft/mc-mods/create).

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `ammo-automation`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
