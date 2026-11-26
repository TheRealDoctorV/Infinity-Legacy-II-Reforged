ServerEvents.recipes(event => {
  event.remove({ id: 'occultism:ritual/summon_wondering_trader' })
  event.remove({ output: 'occultism:spawn_egg/wondering_trader' })
  event.remove({ output: 'occultism:ritual_dummy/summon_wondering_trader' })
})
