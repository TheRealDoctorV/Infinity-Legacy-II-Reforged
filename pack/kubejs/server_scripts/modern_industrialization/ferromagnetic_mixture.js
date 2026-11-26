ServerEvents.recipes(event => {
  event.custom({
    type: 'modern_industrialization:assembler',
    eu: 64,
    duration: 100,
    item_inputs: [
      { item: 'minecraft:lodestone', amount: 1 },
      { item: 'minecraft:iron_ingot', amount: 1 },
      { item: 'minecraft:clay_ball', amount: 2 },
      { item: 'minecraft:slime_ball', amount: 2 },
      { item: 'forbidden_arcanus:wax', amount: 2 }
    ],
    fluid_inputs: [
      { fluid: 'modern_industrialization:lubricant', amount: 1000 }
    ],
    item_outputs: [
      { item: 'forbidden_arcanus:ferrognetic_mixture', amount: 1 }
    ]
  }).id('infinity_legacy:modern_industrialization/assembler/ferromagnetic_mixture')
})
