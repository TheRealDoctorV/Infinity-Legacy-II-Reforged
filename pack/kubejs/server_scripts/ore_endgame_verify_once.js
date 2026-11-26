// Read-only checks. Does not generate terrain, craft items, or change player/quest progress.
var iliiEndgameVerified = false;
ServerEvents.tick(function(event) {
 if (iliiEndgameVerified) return;
 iliiEndgameVerified = true;
 var server = event.server;
 server.scheduleInTicks(100,function() {
  var failures=0;
  function check(name,fn) {try {fn();console.info('[ORE ENDGAME] PASS '+name);} catch(e) {failures++;console.error('[ORE ENDGAME] FAIL '+name+': '+e);}}
  var RL=Java.loadClass('net.minecraft.resources.ResourceLocation');
  var Input=Java.loadClass('com.blakebr0.extendedcrafting.api.TableCraftingInput');
  var List=Java.loadClass('java.util.ArrayList');
  var registry=Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
  var manager=server.getRecipeManager(), reg=server.registryAccess();
  var expected={
  "industrial_matrix_blank": {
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
  },
  "industrial_integration_matrix": {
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
  "per_tick_usage": false,
  "result": {
    "id": "kubejs:industrial_integration_matrix",
    "count": 1
  }
},
  "neural_integration_matrix": {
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
  },
  "integrated_creative_core": {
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
  },
  "creative_bin": {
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
  },
  "creative_energy_cube": {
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
        "item": "evolvedmekanism:multiversal_energy_cube"
      },
      "D": {
        "item": "minecraft:nether_star"
      },
      "C": {
        "item": "kubejs:integrated_creative_core"
      }
    },
    "result": {
      "id": "mekanism:creative_energy_cube",
      "count": 1,
      "components": {
        "mekanism:energy": {
          "energy_containers": [
            9223372036854775807
          ]
        }
      }
    },
    "tier": 3
  },
  "creative_fluid_tank": {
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
  },
  "creative_chemical_tank": {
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
  },
  "creative_tier_installer": {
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
  }
}, ores=[
  {
    "name": "coal",
    "ores": [
      [
        "minecraft:coal_ore",
        "minecraft:deepslate_coal_ore",
        1
      ]
    ],
    "rarity": 64,
    "size": [
      600,
      1000
    ],
    "altitude": [
      8,
      96
    ],
    "dimension": "overworld"
  },
  {
    "name": "iron",
    "ores": [
      [
        "minecraft:iron_ore",
        "minecraft:deepslate_iron_ore",
        9
      ],
      [
        "alltheores:nickel_ore",
        "alltheores:deepslate_nickel_ore",
        1
      ]
    ],
    "rarity": 64,
    "size": [
      700,
      1200
    ],
    "altitude": [
      -48,
      72
    ],
    "dimension": "overworld"
  },
  {
    "name": "copper",
    "ores": [
      [
        "minecraft:copper_ore",
        "minecraft:deepslate_copper_ore",
        9
      ],
      [
        "alltheores:tin_ore",
        "alltheores:deepslate_tin_ore",
        1
      ]
    ],
    "rarity": 64,
    "size": [
      700,
      1200
    ],
    "altitude": [
      -24,
      80
    ],
    "dimension": "overworld"
  },
  {
    "name": "tin",
    "ores": [
      [
        "alltheores:tin_ore",
        "alltheores:deepslate_tin_ore",
        1
      ]
    ],
    "rarity": 96,
    "size": [
      400,
      700
    ],
    "altitude": [
      -32,
      56
    ],
    "dimension": "overworld"
  },
  {
    "name": "osmium",
    "ores": [
      [
        "alltheores:osmium_ore",
        "alltheores:deepslate_osmium_ore",
        1
      ]
    ],
    "rarity": 80,
    "size": [
      500,
      900
    ],
    "altitude": [
      -48,
      48
    ],
    "dimension": "overworld"
  },
  {
    "name": "lead_silver",
    "ores": [
      [
        "alltheores:lead_ore",
        "alltheores:deepslate_lead_ore",
        4
      ],
      [
        "alltheores:silver_ore",
        "alltheores:deepslate_silver_ore",
        1
      ]
    ],
    "rarity": 96,
    "size": [
      400,
      700
    ],
    "altitude": [
      -48,
      32
    ],
    "dimension": "overworld"
  },
  {
    "name": "nickel",
    "ores": [
      [
        "alltheores:nickel_ore",
        "alltheores:deepslate_nickel_ore",
        5
      ],
      [
        "minecraft:iron_ore",
        "minecraft:deepslate_iron_ore",
        1
      ]
    ],
    "rarity": 112,
    "size": [
      350,
      650
    ],
    "altitude": [
      -56,
      24
    ],
    "dimension": "overworld"
  },
  {
    "name": "zinc",
    "ores": [
      [
        "alltheores:zinc_ore",
        "alltheores:deepslate_zinc_ore",
        1
      ]
    ],
    "rarity": 96,
    "size": [
      450,
      750
    ],
    "altitude": [
      -32,
      56
    ],
    "dimension": "overworld"
  },
  {
    "name": "aluminum_bauxite",
    "ores": [
      [
        "alltheores:aluminum_ore",
        "alltheores:deepslate_aluminum_ore",
        1
      ],
      [
        "modern_industrialization:bauxite_ore",
        "modern_industrialization:deepslate_bauxite_ore",
        2
      ]
    ],
    "rarity": 96,
    "size": [
      450,
      750
    ],
    "altitude": [
      0,
      72
    ],
    "dimension": "overworld"
  },
  {
    "name": "gold",
    "ores": [
      [
        "minecraft:gold_ore",
        "minecraft:deepslate_gold_ore",
        4
      ],
      [
        "alltheores:silver_ore",
        "alltheores:deepslate_silver_ore",
        1
      ]
    ],
    "rarity": 128,
    "size": [
      220,
      400
    ],
    "altitude": [
      -56,
      24
    ],
    "dimension": "overworld"
  },
  {
    "name": "redstone",
    "ores": [
      [
        "minecraft:redstone_ore",
        "minecraft:deepslate_redstone_ore",
        1
      ]
    ],
    "rarity": 96,
    "size": [
      400,
      700
    ],
    "altitude": [
      -56,
      0
    ],
    "dimension": "overworld"
  },
  {
    "name": "lapis",
    "ores": [
      [
        "minecraft:lapis_ore",
        "minecraft:deepslate_lapis_ore",
        1
      ]
    ],
    "rarity": 128,
    "size": [
      220,
      400
    ],
    "altitude": [
      -32,
      40
    ],
    "dimension": "overworld"
  },
  {
    "name": "diamond",
    "ores": [
      [
        "minecraft:diamond_ore",
        "minecraft:deepslate_diamond_ore",
        1
      ]
    ],
    "rarity": 192,
    "size": [
      48,
      96
    ],
    "altitude": [
      -56,
      -24
    ],
    "dimension": "overworld"
  },
  {
    "name": "emerald",
    "ores": [
      [
        "minecraft:emerald_ore",
        "minecraft:deepslate_emerald_ore",
        1
      ]
    ],
    "rarity": 192,
    "size": [
      40,
      80
    ],
    "altitude": [
      0,
      96
    ],
    "dimension": "overworld"
  },
  {
    "name": "fluorite",
    "ores": [
      [
        "alltheores:fluorite_ore",
        "alltheores:deepslate_fluorite_ore",
        1
      ]
    ],
    "rarity": 96,
    "size": [
      400,
      700
    ],
    "altitude": [
      -48,
      40
    ],
    "dimension": "overworld"
  },
  {
    "name": "uranium",
    "ores": [
      [
        "alltheores:uranium_ore",
        "alltheores:deepslate_uranium_ore",
        1
      ]
    ],
    "rarity": 144,
    "size": [
      160,
      320
    ],
    "altitude": [
      -56,
      8
    ],
    "dimension": "overworld"
  },
  {
    "name": "sulfur",
    "ores": [
      [
        "alltheores:sulfur_ore",
        "alltheores:deepslate_sulfur_ore",
        1
      ]
    ],
    "rarity": 112,
    "size": [
      300,
      550
    ],
    "altitude": [
      -32,
      48
    ],
    "dimension": "overworld"
  },
  {
    "name": "cinnabar",
    "ores": [
      [
        "alltheores:cinnabar_ore",
        "alltheores:deepslate_cinnabar_ore",
        1
      ]
    ],
    "rarity": 144,
    "size": [
      180,
      320
    ],
    "altitude": [
      -48,
      16
    ],
    "dimension": "overworld"
  },
  {
    "name": "salt",
    "ores": [
      [
        "alltheores:salt_ore",
        "alltheores:deepslate_salt_ore",
        1
      ]
    ],
    "rarity": 112,
    "size": [
      350,
      650
    ],
    "altitude": [
      0,
      64
    ],
    "dimension": "overworld"
  },
  {
    "name": "lignite",
    "ores": [
      [
        "modern_industrialization:lignite_coal_ore",
        "modern_industrialization:deepslate_lignite_coal_ore",
        1
      ]
    ],
    "rarity": 96,
    "size": [
      500,
      900
    ],
    "altitude": [
      0,
      72
    ],
    "dimension": "overworld"
  },
  {
    "name": "antimony",
    "ores": [
      [
        "modern_industrialization:antimony_ore",
        "modern_industrialization:deepslate_antimony_ore",
        1
      ]
    ],
    "rarity": 160,
    "size": [
      160,
      300
    ],
    "altitude": [
      -48,
      24
    ],
    "dimension": "overworld"
  },
  {
    "name": "tungsten",
    "ores": [
      [
        "modern_industrialization:tungsten_ore",
        "modern_industrialization:deepslate_tungsten_ore",
        1
      ]
    ],
    "rarity": 160,
    "size": [
      120,
      240
    ],
    "altitude": [
      -56,
      -8
    ],
    "dimension": "overworld"
  },
  {
    "name": "monazite",
    "ores": [
      [
        "modern_industrialization:monazite_ore",
        "modern_industrialization:deepslate_monazite_ore",
        1
      ]
    ],
    "rarity": 160,
    "size": [
      120,
      240
    ],
    "altitude": [
      -48,
      16
    ],
    "dimension": "overworld"
  },
  {
    "name": "platinum",
    "ores": [
      [
        "alltheores:platinum_ore",
        "alltheores:deepslate_platinum_ore",
        1
      ]
    ],
    "rarity": 192,
    "size": [
      64,
      128
    ],
    "altitude": [
      -56,
      -16
    ],
    "dimension": "overworld"
  },
  {
    "name": "iridium",
    "ores": [
      [
        "alltheores:iridium_ore",
        "alltheores:deepslate_iridium_ore",
        1
      ]
    ],
    "rarity": 256,
    "size": [
      24,
      48
    ],
    "altitude": [
      -56,
      -24
    ],
    "dimension": "overworld"
  },
  {
    "name": "gems",
    "ores": [
      [
        "alltheores:ruby_ore",
        "alltheores:deepslate_ruby_ore",
        1
      ],
      [
        "alltheores:sapphire_ore",
        "alltheores:deepslate_sapphire_ore",
        1
      ],
      [
        "alltheores:peridot_ore",
        "alltheores:deepslate_peridot_ore",
        1
      ]
    ],
    "rarity": 160,
    "size": [
      90,
      180
    ],
    "altitude": [
      -48,
      24
    ],
    "dimension": "overworld"
  },
  {
    "name": "inferium",
    "ores": [
      [
        "mysticalagriculture:inferium_ore",
        "mysticalagriculture:deepslate_inferium_ore",
        4
      ],
      [
        "mysticalagriculture:prosperity_ore",
        "mysticalagriculture:deepslate_prosperity_ore",
        1
      ]
    ],
    "rarity": 112,
    "size": [
      200,
      400
    ],
    "altitude": [
      -48,
      48
    ],
    "dimension": "overworld"
  },
  {
    "name": "prosperity",
    "ores": [
      [
        "mysticalagriculture:prosperity_ore",
        "mysticalagriculture:deepslate_prosperity_ore",
        1
      ]
    ],
    "rarity": 144,
    "size": [
      120,
      240
    ],
    "altitude": [
      -48,
      48
    ],
    "dimension": "overworld"
  },
  {
    "name": "noctis_rozuli",
    "ores": [
      [
        "evolvedmekanism:noctis_rozuli_ore",
        "evolvedmekanism:deepslate_noctis_rozuli_ore",
        1
      ]
    ],
    "rarity": 160,
    "size": [
      100,
      200
    ],
    "altitude": [
      -56,
      0
    ],
    "dimension": "overworld"
  },
  {
    "name": "nether_quartz",
    "ores": [
      [
        "minecraft:nether_quartz_ore",
        null,
        1
      ]
    ],
    "rarity": 64,
    "size": [
      600,
      1000
    ],
    "altitude": [
      10,
      112
    ],
    "dimension": "the_nether"
  },
  {
    "name": "nether_gold",
    "ores": [
      [
        "minecraft:nether_gold_ore",
        null,
        1
      ]
    ],
    "rarity": 96,
    "size": [
      250,
      450
    ],
    "altitude": [
      10,
      112
    ],
    "dimension": "the_nether"
  }
];
  var outputCounts={};
  manager.getRecipes().forEach(function(holder){try {var id=String(holder.value().getResultItem(reg).id);outputCounts[id]=(outputCounts[id]||0)+1;}catch(ignore){}});
  function get(id) {return manager.byKey(RL.parse(id)).orElseThrow().value();}
  Object.keys(expected).forEach(function(name) {check('recipe '+name,function(){
   var spec=expected[name], recipe=get('kubejs:endgame/'+name), out=recipe.getResultItem(reg);
   if(String(out.id)!==spec.result.id || out.getCount()!==1)throw 'wrong output';
   if(outputCounts[spec.result.id]!==1)throw 'output recipes='+outputCounts[spec.result.id];
   if(spec.pattern) {
    var width=spec.pattern[0].length,tier=width===7?3:width===5?2:1, slots=new List();
    spec.pattern.forEach(function(row){row.split('').forEach(function(c){var k=spec.key[c];slots.add(k.item?Item.of(k.item):Item.of(k.items,1,k.components));});});
    if(!recipe.matches(Input.of(width,width,slots,tier),server.overworld()))throw 'valid grid rejected';
    if(String(recipe.assemble(Input.of(width,width,slots,tier),reg).id)!==spec.result.id)throw 'assemble failed';
    slots.set(Math.floor(width*width/2),Item.of('minecraft:dirt'));
    if(recipe.matches(Input.of(width,width,slots,tier),server.overworld()))throw 'wrong ingredient accepted';
    if(name==='neural_integration_matrix') {
     var sample=Item.of('hostilenetworks:prediction',1,{'hostilenetworks:data_model':'extradatamodels:ars_nouveau/starbuncle'});
     var wrong=Item.of('hostilenetworks:prediction',1,{'hostilenetworks:data_model':'hostilenetworks:zombie'});
     var found=false;
     recipe.getIngredients().forEach(function(ing){if(ing.test(sample)){found=true;if(ing.test(wrong))throw 'model component ignored';}});
     if(!found)throw 'model ingredient missing';
    }
   }
   if(name==='industrial_integration_matrix') {
    var chem = recipe.getChemicalInput().getRepresentations().get(0);
    if(String(recipe.getType()) !== 'mekanism:metallurgic_infusing') throw 'wrong machine type';
    if(String(chem.getTypeRegistryName()) !== 'mekanism_extras:spectrum' || chem.getAmount() !== 400) throw 'wrong infusion';
    if(!recipe.test(Item.of('kubejs:industrial_matrix_blank'), chem)) throw 'valid matrix input rejected';
    if(recipe.test(Item.of('minecraft:dirt'), chem)) throw 'wrong item accepted';
    if(recipe.test(Item.of('kubejs:industrial_matrix_blank'), chem.copyWithAmount(399))) throw 'insufficient Spectrum accepted';
    if(recipe.perTickUsage()) throw 'Spectrum charged per tick';
    console.info('[MATRIX INFUSER] PASS input, 400 mB Spectrum, output and insufficient-input rejection');
   }
   if(name==='creative_energy_cube') {
    var type=registry.DATA_COMPONENT_TYPE.get(RL.parse('mekanism:energy'));
    var energy=out.get(type);
    if(energy===null || String(energy.containers().get(0))!=='9223372036854775807')throw 'energy component not exact max long: '+energy;
   }
  });});
  check('existing CraftTweaker milestones',function(){
   var mq=get('crafttweaker:6ce0c2bb-ddc1-4a80-83a8-c63492a3d8f3');
   var disk=get('crafttweaker:6fb91241-3478-49d7-bbcd-96a14bdb21b4');
   function require(recipe,id){var found=false;recipe.getIngredients().forEach(function(i){if(i.test(Item.of(id)))found=true;});if(!found)throw 'missing '+id;}
   ['kubejs:industrial_integration_matrix','mekanismengineering:supraquantum_time_overclocker','jdte:extended_time_accelerator','jdttimeaccelerators:ae2_time_acceleration_card'].forEach(function(id){require(mq,id);});
   ['neoecoae:computation_system_l9','neoecoae:storage_system_l9','insaneae:quantum_cpu','mattercondensertiers:ultimate_matter_condenser','logisticsnetworks:server_rack','logisticsnetworks:dimensional_upgrade','patternchecker:pattern_checker_tool'].forEach(function(id){require(disk,id);});
  });
  check('102 valid ore deposits (31 original + 71 mining) and natural-block whitelist',function(){
   var mod=Java.loadClass('com.endertech.minecraft.mods.adlods.AdLods').getInstance();
   var targets=mod.features.depositGenerator.get().getTargets();
   if(targets.size()!==102)throw 'deposit count='+targets.size();
   var miningCount=0;
   targets.forEach(function(target){if(String(target.getName()).indexOf('ilii_mining_')>=0)miningCount++;});
   if(miningCount!==71)throw 'mining deposit count='+miningCount;
   targets.forEach(function(target){
    if(!target.isValid()||!target.isEnabled()||String(target.getName()).indexOf('ilii_')<0)throw 'invalid target '+target.getName();
    var placements=target.getPlacements();
    ['minecraft:chest','minecraft:spawner','minecraft:stone_bricks','minecraft:cobblestone','minecraft:oak_planks','minecraft:air','minecraft:water','minecraft:bedrock'].forEach(function(id){if(placements.isReplaceable(registry.BLOCK.get(RL.parse(id)).defaultBlockState()))throw 'unsafe replacement '+id;});
    if(placements.getOreBlocks().size()===0)throw 'no ore outputs';
   });
   ores.forEach(function(row){row.ores.forEach(function(x){[x[0],x[1]].forEach(function(id){if(id&&!registry.BLOCK.containsKey(RL.parse(id)))throw 'unknown ore '+id;});});});
   if(mod.features.geodeGenerator.get().getTargets().size()!==0)throw 'extra geodes enabled';
  });
  check('Create Control Panels registered',function(){
   ['control_panel','panel_blueprint'].forEach(function(name){var id='create_controlling:'+name;if(Item.of(id).isEmpty()||String(get(id).getResultItem(reg).id)!==id)throw 'missing item or recipe '+id;});
  });
  check('Reforged Final Assembly quest guide: 20 quests',function(){
   var file=Java.loadClass('dev.ftb.mods.ftbquests.quest.ServerQuestFile').getInstance().get(), found=false;
   file.getAllChapters().forEach(function(ch){if(String(ch.getCodeString())==='294B10E1C8705057'){
    found=true;if(ch.getQuests().size()!==20)throw 'quest count';
    var title=String(ch.getTitle().getString());console.info('[ORE ENDGAME] Quest title='+title);
    if(!/Final Assembly|Integrated.*Endgame/.test(title))throw 'chapter title='+title;
    ch.getQuests().forEach(function(q){if(!q.getRawTitle()||q.getRawDescription().isEmpty())throw 'missing quest text';q.getTasks().forEach(function(t){if(String(t.getCodeString())!=='47B41FCADB63BE3D'&&(t.getItemStack().isEmpty()||t.consumesResources()))throw 'invalid item task';});});
   }});if(!found)throw 'chapter not loaded';
  });

  check('ore frequency 1.5, size unchanged',function(){
   var D=Java.loadClass('com.endertech.minecraft.mods.adlods.deposit.Deposit');
   if(Number(D.globalSpawnRateMultiplier.get())!==1.5||Number(D.globalSizeMultiplier.get())!==1)throw 'ore multipliers not active';
  });
  var added={"crafttweaker:7935c3dd-b55b-4542-a788-2c1071ff37bd": {"id": "mysticalagradditions:creative_essence", "count": 4, "slots": [{"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "kubejs:neural_integration_matrix"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_ingot_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_essence"}, {"id": "mysticalagradditions:insanium_gemstone_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "minecraft:air"}, {"id": "minecraft:air"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "mysticalagradditions:insanium_block"}, {"id": "minecraft:air"}, {"id": "minecraft:air"}], "before": {"mysticalagradditions:insanium_block": 28, "minecraft:air": 14, "mysticalagradditions:insanium_essence": 15, "mysticalagradditions:insanium_gemstone_block": 12, "mysticalagradditions:insanium_ingot_block": 12}, "after": {"mysticalagradditions:insanium_block": 28, "minecraft:air": 14, "mysticalagradditions:insanium_essence": 14, "mysticalagradditions:insanium_gemstone_block": 12, "mysticalagradditions:insanium_ingot_block": 12, "kubejs:neural_integration_matrix": 1}}, "crafttweaker:7ce59297-6a94-4feb-90ad-feeb6aea445a": {"id": "powah:energy_cell_creative", "count": 1, "slots": [{"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:player_transmitter_nitro"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:player_transmitter_nitro"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:solar_panel_nitro"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:solar_panel_nitro"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "kubejs:integrated_creative_core"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:nitro_crystal_block"}, {"id": "avaritia:neutron_ingot"}, {"id": "powahbeyondnitro:energy_cell_singularity"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:solar_panel_nitro"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:nitro_crystal_block"}, {"id": "powah:solar_panel_nitro"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "powah:player_transmitter_nitro"}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:battery_nitro", "components": {"powah:energy_stored": 2000000000}}, {"id": "powah:player_transmitter_nitro"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:neutron_ingot"}, {"id": "avaritia:infinity_ingot"}], "before": {"avaritia:infinity_ingot": 28, "avaritia:neutron_ingot": 8, "powah:player_transmitter_nitro": 4, "powah:battery_nitro": 20, "powah:solar_panel_nitro": 4, "powah:nitro_crystal_block": 16, "powahbeyondnitro:energy_cell_singularity": 1}, "after": {"avaritia:infinity_ingot": 4, "avaritia:neutron_ingot": 31, "powah:player_transmitter_nitro": 4, "powah:battery_nitro": 20, "powah:solar_panel_nitro": 4, "powah:nitro_crystal_block": 16, "kubejs:integrated_creative_core": 1, "powahbeyondnitro:energy_cell_singularity": 1}}, "crafttweaker:70dfa699-f120-4404-8fae-455f438d022e": {"id": "create:creative_crate", "count": 1, "slots": [{"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "create:precision_mechanism"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "avaritia:infinity_catalyst"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_catalyst"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "kubejs:integrated_creative_core"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "create_enchantment_industry:super_experience_block"}, {"id": "avaritia:infinity_totem"}, {"id": "create_enchantment_industry:super_experience_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "create_enchantment_industry:super_experience_block"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_ingot"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "avaritia:infinity_catalyst"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_catalyst"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "create:precision_mechanism"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}], "before": {"projectexpansion:purple_matter_block": 12, "avaritia:infinity_catalyst": 12, "avaritia:infinity_ingot": 12, "avaritia:neutron": 20, "tfmg:steel_mechanism": 8, "create:precision_mechanism": 12, "create_enchantment_industry:super_experience_block": 4, "avaritia:infinity_totem": 1}, "after": {"projectexpansion:purple_matter_block": 12, "create:precision_mechanism": 20, "avaritia:infinity_ingot": 12, "avaritia:infinity_catalyst": 4, "avaritia:neutron": 20, "tfmg:steel_mechanism": 8, "kubejs:integrated_creative_core": 1, "create_enchantment_industry:super_experience_block": 3, "avaritia:infinity_totem": 1}}, "crafttweaker:70dfa699-f120-4404-8fae-455f438d034e": {"id": "createaddition:creative_energy", "count": 1, "slots": [{"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "create:precision_mechanism"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "avaritia:infinity_catalyst"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_catalyst"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "kubejs:integrated_creative_core"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:generator"}, {"id": "createaddition:alternator"}, {"id": "tfmg:generator"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "tfmg:generator"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_ingot"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:neutron"}, {"id": "tfmg:steel_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "create:precision_mechanism"}, {"id": "tfmg:steel_mechanism"}, {"id": "avaritia:neutron"}, {"id": "create:precision_mechanism"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "avaritia:infinity_catalyst"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:neutron"}, {"id": "avaritia:infinity_catalyst"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "create:precision_mechanism"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "avaritia:infinity_ingot"}, {"id": "create:precision_mechanism"}, {"id": "projectexpansion:purple_matter_block"}, {"id": "projectexpansion:purple_matter_block"}], "before": {"projectexpansion:purple_matter_block": 12, "avaritia:infinity_catalyst": 12, "avaritia:infinity_ingot": 12, "avaritia:neutron": 20, "tfmg:steel_mechanism": 8, "create:precision_mechanism": 12, "tfmg:generator": 4, "createaddition:alternator": 1}, "after": {"projectexpansion:purple_matter_block": 12, "create:precision_mechanism": 20, "avaritia:infinity_ingot": 12, "avaritia:infinity_catalyst": 4, "avaritia:neutron": 20, "tfmg:steel_mechanism": 8, "kubejs:integrated_creative_core": 1, "tfmg:generator": 3, "createaddition:alternator": 1}}};
  Object.keys(added).forEach(function(id){check('expanded endgame '+id,function(){
   var spec=added[id],recipe=get(id),slots=new List();
   spec.slots.forEach(function(s){slots.add(s.components?Item.of(s.id,1,s.components):Item.of(s.id));});
   var input=Input.of(9,9,slots,4);
   if(!recipe.matches(input,server.overworld()))throw 'valid grid rejected';
   var out=recipe.assemble(input,reg);
   if(String(out.id)!==spec.id||out.getCount()!==spec.count)throw 'wrong output';
   if(outputCounts[spec.id]!==1)throw 'duplicate output recipes='+outputCounts[spec.id];
   slots.set(id==='crafttweaker:7935c3dd-b55b-4542-a788-2c1071ff37bd'?40:31,Item.of('minecraft:dirt'));
   if(recipe.matches(Input.of(9,9,slots,4),server.overworld()))throw 'missing integration gate accepted';
  });});
  check('PneumaticCraft integration',function(){
   ['pneumaticcraft:creative_compressor','pneumaticcraft:creative_compressed_iron_block'].forEach(function(id){
    var count=0;manager.getRecipes().forEach(function(holder){try{var r=holder.value();if(String(r.getResultItem(reg).id)!==id)return;count++;var matrix=0,iron=0;r.getIngredients().forEach(function(i){if(i.test(Item.of('kubejs:industrial_integration_matrix')))matrix++;if(i.test(Item.of('allthecompressed:compressed_iron_block_3x')))iron++;});if(matrix!==1||iron!==6)throw 'ingredients';}catch(e){if(String(e)==='ingredients')throw e;}});if(count!==1)throw 'recipe count '+id+'='+count;
   });
  });
  console.info('[ORE ENDGAME] COMPLETE failures='+failures);
 });
});
