// Hunting Dimension Reforged 1.0.0 omits its frame block from creative tabs.
// Add the existing block to JEI so its eight native crafting recipes are reachable.
RecipeViewerEvents.addEntries('item', event => {
  event.add('hunting_dimension_reforged:hunting_portal')
})
