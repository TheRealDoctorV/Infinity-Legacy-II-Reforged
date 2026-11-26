<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: reduce)" srcset="docs/assets/reforged-banner-transparent-still.png">
    <img src="docs/assets/reforged-banner-transparent.webp" width="640" alt="Infinity Legacy II: Reforged banner with a rotating purple galaxy">
  </picture>
</p>

<h1 align="center">Infinity Legacy II: Reforged</h1>

<p align="center"><em>Build your legacy. Rewrite the limits.</em></p>

<p align="center"><strong>Technology · Magic · Exploration</strong></p>

<p align="center"><a href="docs/assets/reforged-animated.gif">Square logo</a> · <a href="docs/assets/reforged-banner.webp">Dark banner</a></p>

<p align="center">
  <a href="https://www.minecraft.net/"><img src="https://img.shields.io/badge/Minecraft-1.21.1-7B2CBF?style=for-the-badge" alt="Minecraft 1.21.1"></a>
  <a href="#compatibility-and-status"><img src="https://img.shields.io/badge/NeoForge-21.1.265-7B2CBF?style=for-the-badge" alt="NeoForge 21.1.265"></a>
  <a href="https://www.curseforge.com/minecraft/modpacks/infinity-legacy-2"><img src="https://img.shields.io/badge/Foundation-4.8-7B2CBF?style=for-the-badge" alt="Original pack foundation: 4.8"></a>
</p>
<p align="center">
  <a href="ROADMAP.md"><img src="https://img.shields.io/badge/Status-Development%20Alpha-9D4EDD?style=for-the-badge" alt="Project status: development alpha"></a>
  <a href="LICENSE.md"><img src="https://img.shields.io/badge/License-Component%20specific-7B2CBF?style=for-the-badge" alt="Licensing: component specific"></a>
  <a href="https://github.com/TheRealDoctorV/Infinity-Legacy-II-Reforged/issues/new/choose"><img src="https://img.shields.io/badge/Feedback-Issues-7B2CBF?style=for-the-badge" alt="Report a bug or suggest a feature"></a>
</p>

<p align="center">An independent, unofficial community project built on WesleyJBA's <a href="https://www.curseforge.com/minecraft/modpacks/infinity-legacy-2"><strong>Infinity Legacy II</strong></a>. Maintained by <strong>TheRealDoctorV</strong>.</p>

> **Under development.** Quests, integrations, and balance are evolving. This repository currently contains development sources; a complete installable Reforged release is still being prepared.

---

## Table of contents

- [Custom addons](#custom-addons)
- [Gameplay highlights](#gameplay-highlights)
- [What's in the source](#whats-in-the-source)
- [Compatibility and status](#compatibility-and-status)
- [Development](#development)
- [Credits](#credits)

## Custom addons

The development client includes **26 Reforged modules**. Explore the [addon catalogue](docs/REFORGED-ADDONS.md) for what each one adds, its source code, and links to the original mods.

### Reforged Workshop

Search the workbench catalogue, rotate and zoom the attachment in the 3D preview, and check what materials you need before crafting. [Original mod: TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero)

[![Reforged Workshop attachment table with a full 3D scope preview and materials list](docs/assets/showcase/workshop-3d-preview.png)](docs/assets/showcase/workshop-3d-preview.png)

[Workshop source and documentation](addons/workshop)

### Reforged Builder Selector

Reforged’s **Builder Selector** adds mod categories to the blueprint menu. Open the category chooser and select **Mekanism** to see the five matching blueprints. [Original mod: Multi Builder Tool by igentuman](https://www.curseforge.com/minecraft/mc-mods/multi-builder-tool)

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/assets/showcase/builder-selector-mekanism-still.png">
  <img src="docs/assets/showcase/builder-selector-mekanism.gif" width="520" alt="Reforged Builder Selector opens the category menu, selects Mekanism, and shows five matching blueprints">
</picture>

[View a still of the filtered list](docs/assets/showcase/builder-selector-mekanism-still.png) · [Builder Selector source and documentation](addons/builder-selector)

The separate [Reforged Modular Builder addon](addons/modular-builder) adds [six blueprints for Modular Machinery Reborn](docs/assets/showcase/modular-builder-catalogue.png), including the [Industrial Grade Assembler](docs/assets/showcase/modular-builder-assembled.png).

## Gameplay highlights

Build automated factories, connect magic to your storage network, and work toward an extensive endgame. Reforged combines the Infinity Legacy II **4.8** foundation with expanded quest guidance, custom integrations, and gameplay fixes.

- **Build and automate:** Quest chapters cover Create, Mekanism, Applied Energistics 2, Industrial Foregoing, Modern Industrialization, and more.
- **Explore magic and dangerous worlds:** Follow Ars Nouveau and Thaumaturge questlines, including Thaumic Energistics CE + Applied Energistics 2 guidance, alongside chapters for Ice and Fire, Cataclysm, and When Dungeons Arise.
- **Push into the endgame:** Reforged chapters include Celestech, *Heart of the Void*, *Integrated Endgame*, and the *Dyson Cube Project*.
- **Follow the guidance:** FTB Quests chapters include the main questline, history, tips, and dedicated mod progression.

<details>
<summary><strong>Tech, automation, and building</strong></summary>

Quest chapters cover tech and automation, with recipe, tag, and integration data in KubeJS and CraftTweaker. [Reforged MFM Automation](addons/mfm-automation) adds the **Foam Extractor** and **Amanita Infusion Controller** and documents its Minimum for Maximum dependency.

</details>

<details>
<summary><strong>Magic, exploration, and integrations</strong></summary>

Magic and exploration chapters include **Ars Nouveau**, **Thaumaturge**, **Forbidden Arcanus**, **Occultism**, **Ice and Fire**, **Cataclysm**, and **When Dungeons Arise**. Thaumic Energistics CE + Applied Energistics 2 quest guidance is included.

</details>

<details>
<summary><strong>Quests and endgame</strong></summary>

The quest source includes **Main Questline Part 1**, **Amateur Archaeologist**, **Allthemodium**, **Celestech** chapters, **Heart of the Void**, **Integrated Endgame**, and **Dyson Cube Project**.

</details>

## What's in the source

This first public development snapshot contains selected gameplay sources. Copying this repository into a vanilla instance will not produce a working pack.

The full pack dependency manifest, configurations, and remaining resources needed for a reproducible pack are still being prepared.

| Path | Source |
| --- | --- |
| [`pack/config/ftbquests/quests`](pack/config/ftbquests/quests) | FTB Quests definitions and translations |
| [`pack/kubejs`](pack/kubejs) | Client, server, and startup scripts; recipes, tags, and integration data |
| [`pack/scripts`](pack/scripts) | CraftTweaker scripts |
| [`addons`](addons) | Source and build instructions for the 26 Reforged modules |
| [`docs/source-snapshot.json`](docs/source-snapshot.json) | Initial source inventory and SHA-256 hashes |

## Compatibility and status

| Component | Current development baseline |
| --- | --- |
| Original pack foundation | Infinity Legacy II **4.8** |
| Minecraft | **1.21.1** |
| NeoForge | **21.1.265** |
| Distribution | Development source snapshot; **not installable** |

Compatibility and progression remain under development. See the [roadmap](ROADMAP.md) for packaging and testing work remaining.

**Testing policy:** Tick-acceleration exclusions are currently disabled during development. This is not a final balance decision.

## Development

- [Roadmap](ROADMAP.md) — current work and release preparation.
- [Changelog](CHANGELOG.md) — changes tracked from the source baseline.
- [Issues](https://github.com/TheRealDoctorV/Infinity-Legacy-II-Reforged/issues/new/choose) — report a bug or suggest a feature.
- [Contributing](CONTRIBUTING.md) — proposing and validating changes.
- [Source snapshot details](docs/source-snapshot.json) — imported scope and file inventory.

## Credits

**WesleyJBA** created the original [Infinity Legacy II pack](https://www.curseforge.com/minecraft/modpacks/infinity-legacy-2), which is the foundation for this project. Reforged is an independent, unofficial community version developed with WesleyJBA's permission and independently of Legacy Network. Original authors retain ownership of their work; third-party content remains under its own terms.

**TheRealDoctorV** maintains Infinity Legacy II: Reforged and its custom integrations, fixes, quest additions, and addon development. See [credits and permissions](CREDITS.md) and [licensing](LICENSE.md) for details.
