# Powah and Ars Compatibility

Adapts legacy item data used by the pack, fixes selected Ars Nouveau documentation and Reactive interactions, and adjusts the JEI information shown for Powah thermo materials.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-powah-ars-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Ars Nouveau](https://www.curseforge.com/minecraft/mc-mods/ars-nouveau) | `[5.13.5,5.14)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

This integration also refers to [Powah](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected), [JEI](https://www.curseforge.com/minecraft/mc-mods/jei).

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `powah-ars-compatibility`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
