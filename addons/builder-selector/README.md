# Builder Selector

Adds mod-based browsing and preview controls to MultiBuilder Tool. Includes world and menu preview adjustments, controller and port display, and dismantle hints.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `reforged-builder-selector-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| `mbtool` | `[1.1.31,1.1.32)` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `builder-selector`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

See the module’s [MIT license](LICENSE). The integrated mods keep their own licenses.
