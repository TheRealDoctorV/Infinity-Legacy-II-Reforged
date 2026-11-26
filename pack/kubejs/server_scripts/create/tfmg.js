ServerEvents.recipes(event => {

  event.remove({ id: 'tfmg:mixing/n_semiconductor' })
  event.custom({
    type: 'create:mixing',
    heat_requirement: 'superheated',
    ingredients: [
      {
        type: 'neoforge:compound',
        ingredients: [
          { item: 'tfmg:sulfur_dust' },
          { item: 'immersiveengineering:dust_sulfur' },
          { item: 'alltheores:sulfur' },
          { item: 'mekanism:dust_sulfur' },
          { item: 'modern_industrialization:sulfur_dust' },
          { tag: 'c:dusts/sulfur' }
        ]
      },
      {
        type: 'neoforge:compound',
        ingredients: [
          { item: 'tfmg:silicon_ingot' },
          { item: 'modern_industrialization:silicon_ingot' },
          { item: 'ae2:silicon' },
          { item: 'enderio:silicon' },
          { item: 'oritech:silicon' },
          { tag: 'c:silicon' },
          { tag: 'c:ingots/silicon' }
        ]
      }
    ],
    results: [
      {
        id: 'tfmg:n_semiconductor'
      }
    ]
  })

  event.remove({ id: 'tfmg:mixing/p_semiconductor' })
  event.custom({
    type: 'create:mixing',
    heat_requirement: 'superheated',
    ingredients: [
      {
        type: 'neoforge:compound',
        ingredients: [
          { item: 'tfmg:aluminum_ingot' },
          { item: 'immersiveengineering:ingot_aluminum' },
          { item: 'alltheores:aluminum_ingot' },
          { item: 'modern_industrialization:aluminum_ingot' },
          { item: 'xycraft_world:aluminum_ingot' },
          { tag: 'c:ingots/aluminum' },
          { tag: 'c:ingots/aluminium' }
        ]
      },
      {
        type: 'neoforge:compound',
        ingredients: [
          { item: 'tfmg:silicon_ingot' },
          { item: 'modern_industrialization:silicon_ingot' },
          { item: 'ae2:silicon' },
          { item: 'enderio:silicon' },
          { item: 'oritech:silicon' },
          { tag: 'c:silicon' },
          { tag: 'c:ingots/silicon' }
        ]
      }
    ],
    results: [
      {
        id: 'tfmg:p_semiconductor'
      }
    ]
  })

  event.remove({ id: 'tfmg:casting/plastic_sheet' })
  event.custom({
    type: 'tfmg:casting',
    ingredients: [
      {
        type: 'neoforge:single',
        amount: 144,
        fluid: 'tfmg:molten_plastic'
      }
    ],
    processing_time: 100,
    results: [
      {
        id: 'tfmg:plastic_sheet'
      }
    ]
  })

})
