RecipeViewerEvents.removeEntries('item', event => {
  const hiddenItems = [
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
  hiddenItems.forEach(id => {
    event.remove(id)
  })
})
