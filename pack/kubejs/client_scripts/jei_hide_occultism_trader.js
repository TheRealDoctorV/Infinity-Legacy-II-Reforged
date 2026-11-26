RecipeViewerEvents.removeRecipes(event => {
  event.remove('occultism:ritual/summon_wondering_trader')
})

RecipeViewerEvents.removeEntries('item', event => {
  event.remove('occultism:spawn_egg/wondering_trader')
  event.remove('occultism:ritual_dummy/summon_wondering_trader')
})
