ServerEvents.recipes(event => {
  event.remove({ output: 'modularbees:scented_plank' })
  event.shaped('modularbees:scented_plank', [
    'WNW',
    'PPP',
    'WNW'
  ], {
    W: 'productivebees:wax_block',
    N: 'enderio:vibrant_alloy_nugget',
    P: '#minecraft:planks'
  })

  event.remove({ output: 'mystianapiary:upgrade_block' })
  event.shaped('mystianapiary:upgrade_block', [
    'PTC',
    'BAB',
    'CTP'
  ], {
    P: 'productivelib:upgrade_productivity_3',
    T: 'minecraft:honeycomb',
    C: 'productivelib:upgrade_time_2',
    B: 'megacells:sky_bronze_ingot',
    A: 'productivebees:advanced_oak_beehive'
  })

  event.remove({ output: 'modularbees:modular_beehive_core' })
  event.shaped('modularbees:modular_beehive_core', [
    'SBS',
    'ECA',
    'STS'
  ], {
    S: 'modularbees:scented_plank',
    B: 'productivelib:upgrade_block',
    E: 'productivelib:upgrade_stability',
    C: 'mystianapiary:upgrade_block',
    A: 'productivelib:upgrade_anti_teleport',
    T: 'productivelib:upgrade_time_2'
  })

  event.remove({ output: 'mystianapiary:me_storage_interface' })
  event.custom({
    type: 'extendedcrafting:shaped_table',
    tier: 1,
    pattern: [
      'NAN',
      'QUC',
      'NAN'
    ],
    key: {
      N: { item: 'advancednetherite:netherite_diamond_ingot' },
      A: { item: 'minecraft:honeycomb_block' },
      Q: { item: 'advanced_ae:quantum_core' },
      U: { item: 'mystianapiary:upgrade_block' },
      C: { item: 'extendedae_plus:quantum_storage_core_4' }
    },
    result: {
      id: 'mystianapiary:me_storage_interface',
      count: 1
    }
  })

  const removedOutputs = [
    'mystianapiary:upgrade_centrifuge_t3',
    'mystianapiary:input_block_t3',
    'mystianapiary:input_upgrade_3',
    'mystianapiary:flower_block_t1',
    'mystianapiary:flower_block_t2',
    'mystianapiary:flower_block_t3',
    'mystianapiary:flower_upgrade_1',
    'mystianapiary:flower_upgrade_2',
    'mystianapiary:flower_upgrade_3',
    'mystianapiary:output_block_t1',
    'mystianapiary:output_block_t2',
    'mystianapiary:output_block_t3',
    'mystianapiary:output_upgrade_1',
    'mystianapiary:output_upgrade_2',
    'mystianapiary:output_upgrade_3'
  ]
  removedOutputs.forEach(id => {
    event.remove({ output: id })
  })
})
