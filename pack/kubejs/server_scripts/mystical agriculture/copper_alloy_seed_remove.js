ServerEvents.recipes(event => {
  event.remove({ input: 'mysticalagriculture:copper_alloy_essence' })

  event.remove({ output: 'mysticalagriculture:copper_alloy_seeds' })
  event.remove({ output: 'mysticalagriculture:copper_alloy_essence' })
})
