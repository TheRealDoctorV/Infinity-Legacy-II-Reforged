# TaCZ Render Fix

Corrects a rotation calculation that can produce an invalid render pose while opening TaCZ’s attachment menu. This prevents the brief frame where the gun model vanishes.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-tacz-fix-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0,1.3.0)` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `tacz-render-fix`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
