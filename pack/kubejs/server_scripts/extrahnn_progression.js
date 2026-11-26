// Infinity Legacy II - ExtraHNN progression, 2026-11-16.
// Inspired by the local Project Infinity 0.1 5x5 recipes; adapted to 1.21.1.
// Changes only these fourteen outputs. Trained models are never recipe inputs.
ServerEvents.recipes(function(event) {
  event.remove({output: 'extrahnn:blank_extra_data_model'});
  event.custom({
  "type": "minecraft:crafting_shaped",
  "pattern": [
    "APA",
    "BMB",
    "ARA"
  ],
  "key": {
    "A": {
      "item": "minecraft:diamond"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "B": {
      "item": "hostilenetworks:blank_data_model"
    },
    "M": {
      "item": "hostilenetworks:prediction_matrix"
    },
    "R": {
      "item": "mekanism:alloy_atomic"
    }
  },
  "result": {
    "id": "extrahnn:blank_extra_data_model",
    "count": 1
  }
}).id('kubejs:extrahnn/blank_extra_data_model');
  event.remove({output: 'extrahnn:merger_camera'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "BPEPB",
    "PCACP",
    "EAMAE",
    "PCACP",
    "BPEPB"
  ],
  "key": {
    "B": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "P": {
      "item": "hostilenetworks:prediction_matrix"
    },
    "E": {
      "item": "minecraft:ender_eye"
    },
    "C": {
      "item": "mekanism:elite_control_circuit"
    },
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "M": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:merger_camera",
    "count": 1
  }
}).id('kubejs:extrahnn/merger_camera');
  event.remove({output: 'extrahnn:ultimate_sim_chamber_v1'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ABCBA",
    "BDCDB",
    "AECEA",
    "BDCDB",
    "ABCBA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "B": {
      "item": "minecraft:netherite_ingot"
    },
    "C": {
      "item": "minecraft:ender_eye"
    },
    "D": {
      "item": "hostilenetworks:sim_chamber"
    },
    "E": {
      "item": "extrahnn:blank_extra_data_model"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_sim_chamber_v1",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_sim_chamber_v1');
  event.remove({output: 'extrahnn:ultimate_loot_fabricator_v1'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ABABA",
    "BCCCB",
    "ADADA",
    "BDEDB",
    "ABEBA"
  ],
  "key": {
    "A": {
      "item": "hostilenetworks:prediction_matrix"
    },
    "B": {
      "item": "minecraft:netherite_ingot"
    },
    "C": {
      "item": "hostilenetworks:loot_fabricator"
    },
    "D": {
      "item": "ae2:engineering_processor"
    },
    "E": {
      "item": "mekanism:alloy_atomic"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_loot_fabricator_v1",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_loot_fabricator_v1');
  event.remove({output: 'extrahnn:ultimate_sim_chamber_v2'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACBCA",
    "DEMED",
    "FPGPF",
    "DEMED",
    "ACBCA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:elite_control_circuit"
    },
    "B": {
      "item": "minecraft:netherite_ingot"
    },
    "D": {
      "item": "mekanism:ingot_refined_obsidian"
    },
    "E": {
      "item": "powah:crystal_niotic"
    },
    "M": {
      "item": "extrahnn:ultimate_sim_chamber_v1"
    },
    "F": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "G": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_sim_chamber_v2",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_sim_chamber_v2');
  event.remove({output: 'extrahnn:ultimate_sim_chamber_v3'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACBCA",
    "DEMED",
    "FPGPF",
    "DEMED",
    "ACBCA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:ultimate_control_circuit"
    },
    "B": {
      "item": "minecraft:netherite_block"
    },
    "D": {
      "item": "extendedcrafting:crystaltine_ingot"
    },
    "E": {
      "item": "powah:crystal_spirited"
    },
    "M": {
      "item": "extrahnn:ultimate_sim_chamber_v2"
    },
    "F": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "G": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_sim_chamber_v3",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_sim_chamber_v3');
  event.remove({output: 'extrahnn:ultimate_sim_chamber_v4'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACBCA",
    "DEMED",
    "FPGPF",
    "DEMED",
    "ACBCA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:ultimate_control_circuit"
    },
    "B": {
      "item": "minecraft:nether_star"
    },
    "D": {
      "item": "mekanism:pellet_polonium"
    },
    "E": {
      "item": "powah:crystal_nitro"
    },
    "M": {
      "item": "extrahnn:ultimate_sim_chamber_v3"
    },
    "F": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "G": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_sim_chamber_v4",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_sim_chamber_v4');
  event.remove({output: 'extrahnn:ultimate_loot_fabricator_v2'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACBCA",
    "DEMED",
    "FPGPF",
    "DEMED",
    "ACBCA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:elite_control_circuit"
    },
    "B": {
      "item": "minecraft:netherite_ingot"
    },
    "D": {
      "item": "mekanism:ingot_refined_obsidian"
    },
    "E": {
      "item": "powah:crystal_niotic"
    },
    "M": {
      "item": "extrahnn:ultimate_loot_fabricator_v1"
    },
    "F": {
      "item": "hostilenetworks:prediction_matrix"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "G": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_loot_fabricator_v2",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_loot_fabricator_v2');
  event.remove({output: 'extrahnn:ultimate_loot_fabricator_v3'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACBCA",
    "DEMED",
    "FPGPF",
    "DEMED",
    "ACBCA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:ultimate_control_circuit"
    },
    "B": {
      "item": "minecraft:netherite_block"
    },
    "D": {
      "item": "extendedcrafting:crystaltine_ingot"
    },
    "E": {
      "item": "powah:crystal_spirited"
    },
    "M": {
      "item": "extrahnn:ultimate_loot_fabricator_v2"
    },
    "F": {
      "item": "hostilenetworks:prediction_matrix"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "G": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_loot_fabricator_v3",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_loot_fabricator_v3');
  event.remove({output: 'extrahnn:ultimate_loot_fabricator_v4'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ACBCA",
    "DEMED",
    "FPGPF",
    "DEMED",
    "ACBCA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:ultimate_control_circuit"
    },
    "B": {
      "item": "minecraft:nether_star"
    },
    "D": {
      "item": "mekanism:pellet_polonium"
    },
    "E": {
      "item": "powah:crystal_nitro"
    },
    "M": {
      "item": "extrahnn:ultimate_loot_fabricator_v3"
    },
    "F": {
      "item": "hostilenetworks:prediction_matrix"
    },
    "P": {
      "item": "ae2:engineering_processor"
    },
    "G": {
      "item": "mekanism:steel_casing"
    }
  },
  "result": {
    "id": "extrahnn:ultimate_loot_fabricator_v4",
    "count": 1
  }
}).id('kubejs:extrahnn/ultimate_loot_fabricator_v4');
  event.remove({output: 'extrahnn:upgrade_speed'});
  event.custom({
  "type": "minecraft:crafting_shaped",
  "pattern": [
    "ASA",
    "BCB",
    "DED"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "S": {
      "item": "mekanism:upgrade_speed"
    },
    "B": {
      "item": "powah:crystal_niotic"
    },
    "C": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "D": {
      "item": "minecraft:netherite_ingot"
    },
    "E": {
      "item": "ae2:calculation_processor"
    }
  },
  "result": {
    "id": "extrahnn:upgrade_speed",
    "count": 1
  }
}).id('kubejs:extrahnn/upgrade_speed');
  event.remove({output: 'extrahnn:upgrade_data_kill'});
  event.custom({
  "type": "minecraft:crafting_shaped",
  "pattern": [
    "ABA",
    "CDC",
    "AEA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "B": {
      "item": "minecraft:netherite_sword"
    },
    "C": {
      "item": "powah:crystal_spirited"
    },
    "D": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "E": {
      "item": "extrahnn:upgrade_speed"
    }
  },
  "result": {
    "id": "extrahnn:upgrade_data_kill",
    "count": 1
  }
}).id('kubejs:extrahnn/upgrade_data_kill');
  event.remove({output: 'extrahnn:simulator_modeling'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "ASCSA",
    "PUDUP",
    "CVMVC",
    "PUDUP",
    "ASCSA"
  ],
  "key": {
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "S": {
      "item": "extrahnn:upgrade_speed"
    },
    "C": {
      "item": "mekanism:ultimate_control_circuit"
    },
    "P": {
      "item": "powah:crystal_spirited"
    },
    "U": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "D": {
      "item": "minecraft:netherite_sword"
    },
    "V": {
      "item": "extrahnn:ultimate_sim_chamber_v1"
    },
    "M": {
      "item": "extrahnn:merger_camera"
    }
  },
  "result": {
    "id": "extrahnn:simulator_modeling",
    "count": 1
  }
}).id('kubejs:extrahnn/simulator_modeling');
  event.remove({output: 'extrahnn:upgrade_module_stack'});
  event.custom({
  "type": "extendedcrafting:shaped_table",
  "pattern": [
    "NACAN",
    "APSPA",
    "CDMDC",
    "APUPA",
    "NACAN"
  ],
  "key": {
    "N": {
      "item": "minecraft:netherite_ingot"
    },
    "A": {
      "item": "mekanism:alloy_atomic"
    },
    "C": {
      "item": "mekanism:ultimate_control_circuit"
    },
    "P": {
      "item": "powah:crystal_nitro"
    },
    "S": {
      "item": "minecraft:nether_star"
    },
    "D": {
      "item": "extrahnn:upgrade_data_kill"
    },
    "M": {
      "item": "extrahnn:blank_extra_data_model"
    },
    "U": {
      "item": "extrahnn:upgrade_speed"
    }
  },
  "result": {
    "id": "extrahnn:upgrade_module_stack",
    "count": 1
  }
}).id('kubejs:extrahnn/upgrade_module_stack');
  console.info('[ExtraHNN Balance] Registered 14 progression recipes.');
});
