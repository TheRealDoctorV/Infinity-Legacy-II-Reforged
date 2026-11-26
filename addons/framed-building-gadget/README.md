# Framed Building Gadget

Lets Building Gadget copy a selected FramedBlocks camouflage into its placement preview and placed blocks. Its material calculation includes the camouflage items used by the build.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.3** as `reforged-framed-building-1.0.3.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Building Gadgets 2](https://www.curseforge.com/minecraft/mc-mods/building-gadgets) | `[21.1.1]` | Yes | Both |
| [FramedBlocks](https://www.curseforge.com/minecraft/mc-mods/framedblocks) | `[10.6.3,10.7)` | Yes | Both |
| [FramedBlocks Building Gadgets Support](https://www.curseforge.com/minecraft/mc-mods/framed-block-building-gadgets-implementation) | `[0.1.0]` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `framed-building-gadget`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information. The source for the installed preview behavior was restored from the pack’s later working source and checked against the 1.0.3 JAR.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
