# Ragdoll Impact

Adds directional impulses and limb effects to TaCZ hits in Minecraft. Provides compatible poses for supported creatures and leaves bosses with their own death animations to their native animation.

This source snapshot targets Minecraft **1.21.1** and NeoForge **21.1.265**. The development client uses **1.3.0** as `ilii-ragdoll-impact-1.3.0.jar`.

## Dependencies

| Dependency | Version range | Required | Side |
| --- | --- | --- | --- |
| [Ragdollified](https://www.curseforge.com/minecraft/mc-mods/ragdollified) | `[1.2.2,1.2.3)` | Yes | Both |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) | `[1.2.0,)` | Yes | Both |
| [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) | `[4.9.3,5)` | Yes | Client |
| [Ragdollified Amputation](https://www.curseforge.com/minecraft/mc-mods/ragdollified-amputation) | `[0.1.1-BETA]` | Yes | Both |

The table shows addon dependencies declared to NeoForge. The build uses the development pack’s dependency set, including any libraries bundled by those mods.

## Build

Use Java 21 and the [shared addon builder](../README.md#build-an-addon) with the module name `ragdoll-impact`. The candidate JAR goes to `addons/dist` by default.

The Java 21 rebuild matched the installed class files and resources byte for byte.

## Licensing

The module declares All Rights Reserved. See the [repository licensing notes](../../LICENSE.md).
