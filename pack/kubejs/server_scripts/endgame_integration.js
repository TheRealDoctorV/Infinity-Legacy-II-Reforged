// Infinity Legacy II, 2026-11-16. New technology joins existing endgame branches.
// Does not change automining, TaCZ, Bandits, or the repeatable Creative Alloy recipe.
ServerEvents.recipes(function(event) {
  event.remove({output: 'kubejs:industrial_matrix_blank'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "AECEA",
    "EUMCE",
    "CQFQC",
    "ECMCE",
    "AECEA"
  ],
  "key": {
    "A": {
      "item": "evolvedmekanism:alloy_exoversal"
    },
    "E": {
      "item": "mekanism_extras:alloy_spectrum"
    },
    "C": {
      "item": "evolvedmekanism:multiversal_control_circuit"
    },
    "U": {
      "item": "mekmm:uu_matter"
    },
    "M": {
      "item": "mekanism:pellet_antimatter"
    },
    "Q": {
      "item": "mekanismengineering:quantum_network_controller"
    },
    "F": {
      "item": "evolvedmekanism:alloy_creative"
    }
  },
  "result": {
    "id": "kubejs:industrial_matrix_blank",
    "count": 1
  }
}).id('kubejs:endgame/industrial_matrix_blank');
  event.remove({output: 'kubejs:industrial_integration_matrix'});
  event.custom({
  "type": "mekanism:metallurgic_infusing",
  "chemical_input": {
    "amount": 400,
    "tag": "mekanism_extras:spectrum"
  },
  "item_input": {
    "count": 1,
    "item": "kubejs:industrial_matrix_blank"
  },
  "output": {
    "id": "kubejs:industrial_integration_matrix",
    "count": 1
  },
  "per_tick_usage": false
}).id('kubejs:endgame/industrial_integration_matrix');
  event.remove({output: 'kubejs:neural_integration_matrix'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "IPEPI",
    "PRARP",
    "ESGLE",
    "PDBDP",
    "IPEPI"
  ],
  "key": {
    "I": {
      "item": "mysticalagradditions:insanium_block"
    },
    "P": {
      "item": "neoecoae:superconducting_processor"
    },
    "E": {
      "item": "mekanism:pellet_polonium"
    },
    "R": {
      "item": "omnia:rainbow_essence"
    },
    "A": {
      "type": "neoforge:components",
      "items": "hostilenetworks:prediction",
      "components": {
        "hostilenetworks:data_model": "extradatamodels:ars_nouveau/starbuncle"
      },
      "strict": false
    },
    "B": {
      "type": "neoforge:components",
      "items": "hostilenetworks:prediction",
      "components": {
        "hostilenetworks:data_model": "extradatamodels:ars_nouveau/drygmy"
      },
      "strict": false
    },
    "D": {
      "type": "neoforge:components",
      "items": "hostilenetworks:prediction",
      "components": {
        "hostilenetworks:data_model": "hostilenetworks:ender_dragon"
      },
      "strict": false
    },
    "S": {
      "item": "extrahnn:ultimate_sim_chamber_v3"
    },
    "L": {
      "item": "extrahnn:ultimate_loot_fabricator_v3"
    },
    "G": {
      "item": "ae2growthtiers:quantum_growth_accelerator"
    }
  },
  "result": {
    "id": "kubejs:neural_integration_matrix",
    "count": 1
  }
}).id('kubejs:endgame/neural_integration_matrix');
  event.remove({output: 'kubejs:integrated_creative_core'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ANANA",
    "NCICN",
    "ADQMA",
    "NCBCN",
    "ANANA"
  ],
  "key": {
    "A": {
      "item": "evolvedmekanism:alloy_exoversal"
    },
    "N": {
      "item": "powahbeyondnitro:crystal_singularity"
    },
    "C": {
      "item": "evolvedmekanism:creative_control_circuit"
    },
    "I": {
      "item": "kubejs:industrial_integration_matrix"
    },
    "D": {
      "item": "kubejs:information_disk"
    },
    "Q": {
      "item": "avaritia:infinity_catalyst"
    },
    "M": {
      "item": "molecularmanipulator:transfinite_compute_nexus"
    },
    "B": {
      "item": "kubejs:neural_integration_matrix"
    }
  },
  "result": {
    "id": "kubejs:integrated_creative_core",
    "count": 1
  }
}).id('kubejs:endgame/integrated_creative_core');
  event.remove({output: 'mekanism:creative_bin'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "AASISAA",
    "ABDBDBA",
    "SDAAADS",
    "IBACABI",
    "SDAAADS",
    "ABDBDBA",
    "AASISAA"
  ],
  "key": {
    "A": {
      "item": "evolvedmekanism:alloy_creative"
    },
    "S": {
      "item": "mekanism_extras:alloy_spectrum"
    },
    "I": {
      "item": "avaritia:infinity_ingot"
    },
    "B": {
      "item": "evolvedmekanism:multiversal_bin"
    },
    "D": {
      "item": "minecraft:nether_star"
    },
    "C": {
      "item": "kubejs:integrated_creative_core"
    }
  },
  "result": {
    "id": "mekanism:creative_bin",
    "count": 1
  },
  "tier": 3
}).id('kubejs:endgame/creative_bin');
  event.remove({output: 'mekanism:creative_energy_cube'});
  event.custom(Java.loadClass("com.google.gson.JsonParser").parseString("{\"type\": \"extendedcrafting:shaped_table\", \"pattern\": [\"AASISAA\", \"ABDBDBA\", \"SDAAADS\", \"IBACABI\", \"SDAAADS\", \"ABDBDBA\", \"AASISAA\"], \"key\": {\"A\": {\"item\": \"evolvedmekanism:alloy_creative\"}, \"S\": {\"item\": \"mekanism_extras:alloy_spectrum\"}, \"I\": {\"item\": \"avaritia:infinity_ingot\"}, \"B\": {\"item\": \"evolvedmekanism:multiversal_energy_cube\"}, \"D\": {\"item\": \"minecraft:nether_star\"}, \"C\": {\"item\": \"kubejs:integrated_creative_core\"}}, \"result\": {\"id\": \"mekanism:creative_energy_cube\", \"count\": 1, \"components\": {\"mekanism:energy\": {\"energy_containers\": [9223372036854775807]}}}, \"tier\": 3}").getAsJsonObject()).id('kubejs:endgame/creative_energy_cube');
  event.remove({output: 'mekanism:creative_fluid_tank'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "AASISAA",
    "ABDBDBA",
    "SDAAADS",
    "IBACABI",
    "SDAAADS",
    "ABDBDBA",
    "AASISAA"
  ],
  "key": {
    "A": {
      "item": "evolvedmekanism:alloy_creative"
    },
    "S": {
      "item": "mekanism_extras:alloy_spectrum"
    },
    "I": {
      "item": "avaritia:infinity_ingot"
    },
    "B": {
      "item": "evolvedmekanism:multiversal_fluid_tank"
    },
    "D": {
      "item": "minecraft:nether_star"
    },
    "C": {
      "item": "kubejs:integrated_creative_core"
    }
  },
  "result": {
    "id": "mekanism:creative_fluid_tank",
    "count": 1
  },
  "tier": 3
}).id('kubejs:endgame/creative_fluid_tank');
  event.remove({output: 'mekanism:creative_chemical_tank'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "AASISAA",
    "ABDBDBA",
    "SDAAADS",
    "IBACABI",
    "SDAAADS",
    "ABDBDBA",
    "AASISAA"
  ],
  "key": {
    "A": {
      "item": "evolvedmekanism:alloy_creative"
    },
    "S": {
      "item": "mekanism_extras:alloy_spectrum"
    },
    "I": {
      "item": "avaritia:infinity_ingot"
    },
    "B": {
      "item": "evolvedmekanism:multiversal_chemical_tank"
    },
    "D": {
      "item": "minecraft:nether_star"
    },
    "C": {
      "item": "kubejs:integrated_creative_core"
    }
  },
  "result": {
    "id": "mekanism:creative_chemical_tank",
    "count": 1
  },
  "tier": 3
}).id('kubejs:endgame/creative_chemical_tank');
  event.remove({output: 'evolvedmekanism:creative_tier_installer'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACA",
    "BIB",
    "ACA"
  ],
  "key": {
    "A": {
      "item": "evolvedmekanism:alloy_creative"
    },
    "C": {
      "item": "evolvedmekanism:creative_control_circuit"
    },
    "I": {
      "item": "kubejs:integrated_creative_core"
    },
    "B": {
      "item": "avaritia:infinity_ingot"
    }
  },
  "result": {
    "id": "evolvedmekanism:creative_tier_installer",
    "count": 1
  }
}).id('kubejs:endgame/creative_tier_installer');
});
