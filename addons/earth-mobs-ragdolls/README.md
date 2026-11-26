# Earth Mobs Ragdoll Models

Preserves Earth Mobs geometry and visible details, including flower layers and melon heads, when a mob becomes a client-side ragdoll.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.0.0** as `ilii-earth-ragdolls-1.0.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Ragdollified](https://www.curseforge.com/minecraft/mc-mods/ragdollified) | `[1.2.2,1.2.3)` | Yes | Client |
| [Earth Mobs](https://www.curseforge.com/minecraft/mc-mods/earth-mobs) | `[1.21.1-19.3.0]` | Yes | Client |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `earth-mobs-ragdolls`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class inventory and resources. A comparison of compiled instructions accounted for differences in compiler-generated names, method order, or debug information.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
