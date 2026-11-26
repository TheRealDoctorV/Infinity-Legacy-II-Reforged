ServerEvents.recipes(event => {
  event.shaped(
    Item.of('minecraft:potion[potion_contents={potion:"mutantmonsters:chemical_x"}]'),
    [
      'SFS',
      'GPG',
      'SDS'
    ],
    {
      P: ['minecraft:glass_bottle', 'minecraft:potion'],
      F: 'minecraft:fermented_spider_eye',
      G: 'minecraft:ghast_tear',
      D: 'minecraft:dragon_breath',
      S: 'minecraft:magma_cream'
    }
  ).id('kubejs:chemical_x_potion')

  event.recipes.create.mixing(
    '2x minecraft:splash_potion[potion_contents={potion:"mutantmonsters:chemical_x"}]',
    [
      'minecraft:potion[potion_contents={potion:"mutantmonsters:chemical_x"}]',
      'minecraft:gunpowder',
      'minecraft:blaze_powder'
    ]
  ).superheated().id('kubejs:chemical_x_splash_mixing')
})
