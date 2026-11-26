# Unified Compatibility

Consolidates pack-specific fixes for mining tools, CelesTech asteroid ores, and chest access. It also adjusts several tick-acceleration integrations, corrects AE2 and Thaumic Energistics behavior, and makes Incoming status text easier to read.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.4** as `ilii-compat-1.0.4.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Applied Energistics 2](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2) | `[19.2.19,20)` | Yes | Both |
| [Thaumic Energistics CE](https://www.curseforge.com/minecraft/mc-mods/thaumic-energistics-ce) | `[2.7.5.5,3)` | Yes | Both |
| [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) | `[19.70.0.469,20)` | No | Client |
| [InsaneAE](https://www.curseforge.com/minecraft/mc-mods/insaneae) | `[1.1.3,1.2)` | Yes | Both |
| [Applied Enhancements](https://www.curseforge.com/minecraft/mc-mods/applied-enhancements) | `[1.1.6,1.2)` | No | Client |
| [Incoming](https://www.curseforge.com/minecraft/mc-mods/incoming) | `[3.13.0,3.14)` | No | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `unified-compatibility`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
