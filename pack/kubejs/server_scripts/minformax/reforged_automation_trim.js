// Retire only our optional MFM automation routes. Native crafting stays unchanged.
ServerEvents.recipes(event => {
  event.remove({ id: 'reforged:mfm_automation/quantum_ingot_mixing' })
  event.remove({ id: 'reforged:mfm_automation/frozen_core_compacting' })
  event.remove({ id: 'reforged:mfm_automation/frozen_crystal_freezing' })
  event.remove({ id: 'reforged:mfm_automation/yinmin_ingot_blasting' })
  event.remove({ id: 'reforged:mfm_automation/amanita_ingot_infusion' })
  event.remove({ id: 'reforged:mfm_automation/heliodor_ingot_blasting' })
  event.remove({ id: 'reforged_mfm:amanita_infusion_controller' })
})
