# JEI Cleanup

Adds JEI acquisition and recipe links for custom Productive Bees entries, orders endgame seeds, and filters redundant Reactive book listings. Also adds Reforged naming to relevant JEI entries.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.2.0** as `reforged-jei-cleanup-1.2.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Productive Bees](https://www.curseforge.com/minecraft/mc-mods/productivebees) | `[1.21.1-13.14.0,1.21.1-14)` | Yes | Client |
| [Extended Crafting](https://www.curseforge.com/minecraft/mc-mods/extended-crafting) | `[7.0.9,8)` | Yes | Client |
| [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) | `[19,)` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `jei-cleanup`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
