RecipeViewerEvents.removeRecipes(event => {
  const reliquaryMagazineRecipesToHide = [
    'reliquary:magazines/neutral_magazine',
    'reliquary:magazines/exorcism_magazine',
    'reliquary:magazines/blaze_magazine',
    'reliquary:magazines/ender_magazine',
    'reliquary:magazines/concussive_magazine',
    'reliquary:magazines/buster_magazine',
    'reliquary:magazines/seeker_magazine',
    'reliquary:magazines/sand_magazine',
    'reliquary:magazines/storm_magazine'
  ]

  reliquaryMagazineRecipesToHide.forEach(id => {
    event.remove(id)
  })
})
