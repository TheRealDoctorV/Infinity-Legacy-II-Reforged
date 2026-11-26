# Support Hand

Improves how the player’s support hand, arm and sleeve follow a TaCZ model and its attachments in the client renderer.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.1.7** as `reforged-support-hand-1.1.7.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0,1.3.0)` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `support-hand`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
