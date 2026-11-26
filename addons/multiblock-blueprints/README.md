# Multiblock Blueprints

Extends MultiBuilder Tool with large multiblock blueprints and formation checks. Integrates supported reactors, Mekanism generators, and AE2 storage into the building workflow.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-blueprints-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Multi Builder Tool](https://www.curseforge.com/minecraft/mc-mods/multi-builder-tool) | `[1.1.31,1.1.32)` | Yes | Both |
| [Extreme Reactors](https://www.curseforge.com/minecraft/mc-mods/extreme-reactors) | `[1.21.1-2.4.28]` | Yes | Both |
| [Mekanism: Generators](https://www.curseforge.com/minecraft/mc-mods/mekanism-generators) | `[10.7,)` | Yes | Both |
| [Applied Energistics 2](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2) | `[19,)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `multiblock-blueprints`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
