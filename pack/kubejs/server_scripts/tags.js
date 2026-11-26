ServerEvents.tags('item', event => {
  event.add('c:silicon', ['tfmg:silicon_ingot', 'modern_industrialization:silicon_ingot', 'oritech:silicon', 'ae2:silicon', 'enderio:silicon'])
  event.add('c:ingots/silicon', ['tfmg:silicon_ingot', 'modern_industrialization:silicon_ingot', 'oritech:silicon', 'ae2:silicon', 'enderio:silicon'])
  event.add('c:ingots/aluminum', ['immersiveengineering:ingot_aluminum', 'alltheores:aluminum_ingot', 'modern_industrialization:aluminum_ingot', 'tfmg:aluminum_ingot', 'xycraft_world:aluminum_ingot'])
  event.add('c:ingots/aluminium', ['immersiveengineering:ingot_aluminum', 'alltheores:aluminum_ingot', 'modern_industrialization:aluminum_ingot', 'tfmg:aluminum_ingot', 'xycraft_world:aluminum_ingot'])
  event.add('c:dusts/sulfur', ['immersiveengineering:dust_sulfur', 'alltheores:sulfur', 'mekanism:dust_sulfur', 'modern_industrialization:sulfur_dust', 'tfmg:sulfur_dust', 'tfmg:sulfur'])

  event.add('c:plates/rubber', ['modern_industrialization:rubber_sheet', 'tfmg:rubber_sheet'])
  event.add('c:rubber_sheets', ['modern_industrialization:rubber_sheet', 'tfmg:rubber_sheet'])

  event.add('c:sawdust', ['immersiveengineering:dust_wood', 'immersiveengineering:sawdust', 'mekanism:sawdust'])
  event.add('c:dusts/wood', ['immersiveengineering:dust_wood', 'immersiveengineering:sawdust', 'mekanism:sawdust'])

  event.add('c:storage_blocks/rose_quartz', 'create:rose_quartz_block')

  event.remove('minecraft:redstone_ores', 'regions_unexplored:raw_redstone_block')
  event.remove('c:ores/redstone', 'regions_unexplored:raw_redstone_block')
})

ServerEvents.tags('block', event => {
  const mystianBlocks = [
    'mystianapiary:upgrade_block',
    'mystianapiary:input_block',
    'mystianapiary:input_block_t1',
    'mystianapiary:input_block_t2',
    'mystianapiary:input_block_t3',
    'mystianapiary:flower_block',
    'mystianapiary:flower_block_t1',
    'mystianapiary:flower_block_t2',
    'mystianapiary:flower_block_t3',
    'mystianapiary:output_block',
    'mystianapiary:output_block_t1',
    'mystianapiary:output_block_t2',
    'mystianapiary:output_block_t3'
  ]

  event.add('justdirethings:tick_speed_deny', mystianBlocks)
  event.add('industrialforegoingsouls:cant_accelerate', mystianBlocks)
  event.add('c:cant_tick_accelerate', mystianBlocks)
})
