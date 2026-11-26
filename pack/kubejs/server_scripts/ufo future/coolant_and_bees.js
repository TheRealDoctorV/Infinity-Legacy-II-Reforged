ServerEvents.recipes(event => {
  event.remove({ id: 'ufo:universal/qmf/stable_coolant_t3' })
  event.remove({ id: 'ufo:universal/quantum_cryoforge/stable_coolant_t3' })
  event.remove({ id: 'ufo:universal/qmf/bee/scrap_bee' })

  event.custom({
    type: 'ufo:universal_multiblock',
    energy: 50000000,
    fluid_inputs: [
      {
        amount: 128000,
        fluid: {
          amount: 1,
          id: 'ufo:source_gelid_cryotheum'
        }
      }
    ],
    fluid_output: {
      amount: 1,
      id: 'ufo:source_stable_coolant'
    },
    fluid_output_amount: 128000,
    item_inputs: [
      {
        amount: 256,
        ingredient: {
          item: 'minecraft:blue_ice'
        }
      },
      {
        amount: 64,
        ingredient: {
          item: 'ufo:obsidian_matrix'
        }
      },
      {
        amount: 16,
        ingredient: {
          item: 'ufo:quantum_anomaly'
        }
      }
    ],
    machine: 'qmf',
    recipe_name: 'universal/qmf/stable_coolant_t3',
    required_tier: 2,
    time: 9600
  }).id('kubejs:qmf_stable_coolant_t2')

  event.custom({
    type: 'ufo:universal_multiblock',
    energy: 50000000,
    fluid_inputs: [
      {
        amount: 128000,
        fluid: {
          amount: 1,
          id: 'ufo:source_gelid_cryotheum'
        }
      }
    ],
    fluid_output: {
      amount: 1,
      id: 'ufo:source_stable_coolant'
    },
    fluid_output_amount: 128000,
    item_inputs: [
      {
        amount: 256,
        ingredient: {
          item: 'minecraft:blue_ice'
        }
      },
      {
        amount: 64,
        ingredient: {
          item: 'ufo:obsidian_matrix'
        }
      },
      {
        amount: 16,
        ingredient: {
          item: 'ufo:quantum_anomaly'
        }
      }
    ],
    machine: 'quantum_cryoforge',
    recipe_name: 'universal/quantum_cryoforge/stable_coolant_t3',
    required_tier: 2,
    time: 9600
  }).id('kubejs:cryoforge_stable_coolant_t2')

  event.custom({
    type: 'ufo:universal_multiblock',
    machine: 'qmf',
    recipe_name: 'universal/qmf/bee/scrap_bee',
    item_inputs: [
      {
        amount: 1024,
        ingredient: {
          item: 'ufo:scrap'
        }
      },
      {
        amount: 64,
        ingredient: {
          item: 'ufo:obsidian_matrix'
        }
      },
      {
        amount: 8,
        ingredient: {
          item: 'ufo:dimensional_processor'
        }
      },
      {
        amount: 4,
        ingredient: {
          item: 'ufo:quantum_anomaly'
        }
      }
    ],
    fluid_inputs: [
      {
        amount: 64000,
        fluid: {
          amount: 1,
          id: 'minecraft:water'
        }
      }
    ],
    item_output: {
      id: 'productivebees:spawn_egg_configurable_bee',
      components: {
        'minecraft:entity_data': {
          type: 'productivebees:scrap',
          id: 'productivebees:configurable_bee'
        }
      },
      count: 1
    },
    energy: 150000000,
    time: 2400,
    required_tier: 1
  }).id('kubejs:qmf_scrap_bee_t1')

  event.custom({
    type: 'ufo:universal_multiblock',
    machine: 'qmf',
    recipe_name: 'universal/qmf/bee/white_dwarf_bee',
    item_inputs: [
      {
        amount: 64,
        ingredient: {
          item: 'ufo:white_dwarf_fragment_block'
        }
      },
      {
        amount: 16,
        ingredient: {
          item: 'ufo:obsidian_matrix'
        }
      },
      {
        amount: 8,
        ingredient: {
          item: 'ufo:dimensional_processor'
        }
      },
      {
        amount: 4,
        ingredient: {
          item: 'ufo:quantum_anomaly'
        }
      },
      {
        amount: 1,
        ingredient: {
          item: 'minecraft:bee_spawn_egg'
        }
      }
    ],
    fluid_inputs: [
      {
        amount: 32000,
        fluid: {
          amount: 1,
          id: 'ufo:source_liquid_starlight_fluid'
        }
      }
    ],
    item_output: {
      id: 'productivebees:spawn_egg_configurable_bee',
      components: {
        'minecraft:entity_data': {
          type: 'productivebees:white_dwarf_fragment',
          id: 'productivebees:configurable_bee'
        }
      },
      count: 1
    },
    energy: 250000000,
    time: 2400,
    required_tier: 1
  }).id('kubejs:qmf_white_dwarf_bee_t1')

  event.custom({
    type: 'ufo:universal_multiblock',
    machine: 'qmf',
    recipe_name: 'universal/qmf/bee/neutron_star_bee',
    item_inputs: [
      {
        amount: 64,
        ingredient: {
          item: 'ufo:neutron_star_fragment_block'
        }
      },
      {
        amount: 32,
        ingredient: {
          item: 'minecraft:nether_star'
        }
      },
      {
        amount: 16,
        ingredient: {
          item: 'ufo:obsidian_matrix'
        }
      },
      {
        amount: 8,
        ingredient: {
          item: 'ufo:white_dwarf_matter'
        }
      },
      {
        amount: 1,
        ingredient: {
          type: 'productivebees:component',
          components: {
            'minecraft:entity_data': {
              type: 'productivebees:white_dwarf_fragment',
              id: 'productivebees:configurable_bee'
            }
          },
          items: 'productivebees:spawn_egg_configurable_bee'
        }
      }
    ],
    fluid_inputs: [
      {
        amount: 64000,
        fluid: {
          amount: 1,
          id: 'ufo:source_liquid_starlight_fluid'
        }
      }
    ],
    item_output: {
      id: 'productivebees:spawn_egg_configurable_bee',
      components: {
        'minecraft:entity_data': {
          type: 'productivebees:neutron_star_fragment',
          id: 'productivebees:configurable_bee'
        }
      },
      count: 1
    },
    energy: 500000000,
    time: 3600,
    required_tier: 2
  }).id('kubejs:qmf_neutron_star_bee_t2')

  event.custom({
    type: 'ufo:universal_multiblock',
    machine: 'qmf',
    recipe_name: 'universal/qmf/bee/pulsar_bee',
    item_inputs: [
      {
        amount: 64,
        ingredient: {
          item: 'ufo:pulsar_fragment_block'
        }
      },
      {
        amount: 32,
        ingredient: {
          item: 'minecraft:lodestone'
        }
      },
      {
        amount: 16,
        ingredient: {
          item: 'ufo:quantum_anomaly'
        }
      },
      {
        amount: 8,
        ingredient: {
          item: 'ufo:neutron_star_matter'
        }
      },
      {
        amount: 1,
        ingredient: {
          type: 'productivebees:component',
          components: {
            'minecraft:entity_data': {
              type: 'productivebees:neutron_star_fragment',
              id: 'productivebees:configurable_bee'
            }
          },
          items: 'productivebees:spawn_egg_configurable_bee'
        }
      }
    ],
    fluid_inputs: [
      {
        amount: 128000,
        fluid: {
          amount: 1,
          id: 'ufo:source_temporal_fluid'
        }
      }
    ],
    item_output: {
      id: 'productivebees:spawn_egg_configurable_bee',
      components: {
        'minecraft:entity_data': {
          type: 'productivebees:pulsar_fragment',
          id: 'productivebees:configurable_bee'
        }
      },
      count: 1
    },
    energy: 1000000000,
    time: 4800,
    required_tier: 3
  }).id('kubejs:qmf_pulsar_bee_t3')
})
