// The MI Polarizer replaces the old Foam Extractor in the progression.
RecipeViewerEvents.removeEntries('item', event => {
  event.remove('reforged_mfm:foam_extractor')
})
