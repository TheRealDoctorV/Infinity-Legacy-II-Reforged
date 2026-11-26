ServerEvents.recipes(event => {
  event.custom({
    type: 'silentgear:alloy_making/metal',
    ingredients: [
      { tag: 'c:ingots/allthemodium' },
      { tag: 'c:ingots/netherite' },
      { tag: 'c:ingots/blaze_gold' },
      { item: 'allthemodium:allthemodium_upgrade_smithing_template' }
    ],
    result: {
      count: 4,
      item: 'kubejs:harmonized_allthemodium'
    }
  }).id('kubejs:alloy_making/harmonized_allthemodium')

  event.custom({
    type: 'silentgear:alloy_making/metal',
    ingredients: [
      { tag: 'c:ingots/vibranium' },
      { item: 'kubejs:harmonized_allthemodium' },
      { tag: 'c:ingots/crimson_steel' },
      { item: 'allthemodium:vibranium_upgrade_smithing_template' }
    ],
    result: {
      count: 4,
      item: 'kubejs:harmonized_vibranium'
    }
  }).id('kubejs:alloy_making/harmonized_vibranium')

  event.custom({
    type: 'silentgear:alloy_making/metal',
    ingredients: [
      { tag: 'c:ingots/unobtainium' },
      { item: 'kubejs:harmonized_vibranium' },
      { tag: 'c:ingots/tyrian_steel' },
      { item: 'allthemodium:unobtainium_upgrade_smithing_template' }
    ],
    result: {
      count: 4,
      item: 'kubejs:harmonized_unobtainium'
    }
  }).id('kubejs:alloy_making/harmonized_unobtainium')
})

ServerEvents.tags('item', event => {
  event.add('c:ingots', 'kubejs:harmonized_allthemodium')
  event.add('c:ingots', 'kubejs:harmonized_vibranium')
  event.add('c:ingots', 'kubejs:harmonized_unobtainium')
})
