// Infinity Legacy II: repeatable late-industrial Omnia progression, 2026-11-16.
// A 7x7 grid requires an Elite table or larger. All 49 inputs are consumed.
// One Universal Seed still costs eight Rainbow Essence; no creative-tier materials.
ServerEvents.recipes(function(event) {
  event.remove({output: 'omnia:rainbow_essence'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ISSSSSI",
    "SAQXQAS",
    "SENPNES",
    "SXPDPXS",
    "SENPNES",
    "SAQXQAS",
    "ISSSSSI"
  ],
  "key": {
    "I": {
      "item": "mysticalagradditions:insanium_block"
    },
    "S": {
      "item": "mysticalagriculture:supremium_block"
    },
    "A": {
      "item": "mysticalagriculture:awakened_supremium_block"
    },
    "Q": {
      "item": "neoecoae:superconducting_processor"
    },
    "X": {
      "item": "powah:nitro_crystal_block"
    },
    "E": {
      "item": "evolvedmekanism:alloy_exoversal"
    },
    "N": {
      "item": "minecraft:nether_star"
    },
    "P": {
      "item": "mekanism:pellet_polonium"
    },
    "D": {
      "item": "industrialforegoing:machine_frame_supreme"
    }
  },
  "result": {
    "id": "omnia:rainbow_essence",
    "count": 1
  }
}).id('kubejs:expansion/omnia_rainbow_essence');
});
