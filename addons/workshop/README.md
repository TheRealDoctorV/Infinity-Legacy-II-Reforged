# Reforged Workshop

Adds a searchable TaCZ workbench catalogue with an inventory-aware materials list and 3D previews you can rotate and zoom. [See the Attachment Table in game](../../docs/assets/showcase/workshop-3d-preview.png).

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.1.5** as `reforged-workshop-1.1.5.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0-hotfix]` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `workshop`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
