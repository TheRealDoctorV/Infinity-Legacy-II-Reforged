// Amanita Controller is retired from acquisition; existing placed blocks remain registered.
RecipeViewerEvents.removeEntries('item', event => {
  event.remove('reforged_mfm:amanita_infusion_controller')
})
