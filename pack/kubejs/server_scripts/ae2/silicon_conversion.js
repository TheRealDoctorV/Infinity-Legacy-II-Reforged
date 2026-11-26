ServerEvents.recipes(event => {
  event.remove({ id: 'productivebees:centrifuge/materials/honeycomb_silicon' })
  event.custom({
    type: 'productivebees:centrifuge',
    ingredient: {
      type: 'productivebees:component',
      components: {
        'productivebees:bee_type': 'productivebees:silicon'
      },
      items: 'productivebees:configurable_honeycomb'
    },
    outputs: [
      {
        item: {
          item: 'productivebees:wax'
        }
      },
      {
        chance: 0.5,
        item: {
          item: 'ae2:silicon'
        }
      }
    ]
  }).id('infinity_legacy:centrifuge/silicon_comb_to_ae2')

  event.remove({ id: 'extendedae:silicon_block' })
  event.shaped('extendedae:silicon_block', [
    'SSS',
    'SSS',
    'SSS'
  ], {
    S: '#c:silicon'
  }).id('infinity_legacy:crafting/silicon_block_from_tag')
})
