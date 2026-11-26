// Quantum Foam is now automated in the standard MI Polarizer.
// Keep the legacy block registered so existing placed blocks remain intact.
ServerEvents.recipes(event => {
  event.remove({ id: 'reforged_mfm:foam_extractor' })
})
