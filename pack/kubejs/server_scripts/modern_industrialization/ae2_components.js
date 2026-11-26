ServerEvents.recipes(event => {
  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 32,
    duration: 20,
    item_inputs: [
      { item: 'minecraft:gold_ingot', amount: 16 },
      { item: 'ae2:printed_silicon', amount: 16 },
      { item: 'minecraft:redstone', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:logic_processor', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/logic_processor')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 32,
    duration: 20,
    item_inputs: [
      { item: 'ae2:certus_quartz_crystal', amount: 16 },
      { item: 'ae2:printed_silicon', amount: 16 },
      { item: 'minecraft:redstone', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:calculation_processor', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/calculation_processor')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 32,
    duration: 20,
    item_inputs: [
      { item: 'minecraft:diamond', amount: 16 },
      { item: 'ae2:printed_silicon', amount: 16 },
      { item: 'minecraft:redstone', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:engineering_processor', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/engineering_processor')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 32,
    duration: 20,
    item_inputs: [
      { item: 'ae2:certus_quartz_crystal', amount: 16 },
      { item: 'ae2:logic_processor', amount: 16 },
      { item: 'minecraft:redstone', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:cell_component_1k', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/cell_component_1k')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 32,
    duration: 20,
    item_inputs: [
      { item: 'ae2:cell_component_1k', amount: 48 },
      { item: 'ae2:calculation_processor', amount: 16 },
      { item: 'minecraft:redstone', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:cell_component_4k', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/cell_component_4k')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 64,
    duration: 20,
    item_inputs: [
      { item: 'ae2:cell_component_4k', amount: 48 },
      { item: 'ae2:engineering_processor', amount: 16 },
      { item: 'minecraft:redstone', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:cell_component_16k', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/cell_component_16k')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 64,
    duration: 20,
    item_inputs: [
      { item: 'ae2:cell_component_16k', amount: 48 },
      { item: 'ae2:logic_processor', amount: 16 },
      { item: 'minecraft:glowstone_dust', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 250 }
    ],
    item_outputs: [
      { item: 'ae2:cell_component_64k', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/cell_component_64k')

  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 128,
    duration: 20,
    item_inputs: [
      { item: 'ae2:cell_component_64k', amount: 48 },
      { item: 'ae2:engineering_processor', amount: 16 },
      { item: 'minecraft:glowstone_dust', amount: 16 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 500 }
    ],
    item_outputs: [
      { item: 'ae2:cell_component_256k', amount: 16 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/cell_component_256k')
})
