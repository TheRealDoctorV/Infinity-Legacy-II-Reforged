# Modular Builder

This Reforged integration supplies six blueprints for Modular Machinery Reborn machines and integrates their placement, material checks and storage access. It extends [Multi Builder Tool by igentuman](https://www.curseforge.com/minecraft/mc-mods/multi-builder-tool), which provides the blueprint chooser and building tool.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-modular-builder-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Multi Builder Tool](https://www.curseforge.com/minecraft/mc-mods/multi-builder-tool) | `[1.1.31,1.1.32)` | Yes | Both |
| [Modular Machinery Reborn](https://www.curseforge.com/minecraft/mc-mods/modular-machinery-reborn) | `[3.0.26,3.0.27)` | Yes | Both |
| [Applied Energistics 2](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2) | `[0,)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `modular-builder`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
