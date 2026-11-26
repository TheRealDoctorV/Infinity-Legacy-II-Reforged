# Field Salvage

Adds a salvage bench that shows what materials and fittings can be recovered from surplus TaCZ equipment. Also adjusts weapon and attachment selections for supported enemy mods.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.2.6** as `field-salvage-1.2.6.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0-hotfix]` | Yes | Both |
| [TaCZ Bandits](https://www.curseforge.com/minecraft/mc-mods/tacz-bandits) | `[1.3]` | Yes | Both |
| [TaCZ Simple Enemy (unofficial port)](https://www.curseforge.com/minecraft/mc-mods/tacz-simple-enemy-unofficial-port) | `[1.21.1-0.1.6-hotfix.1]` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `field-salvage`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
