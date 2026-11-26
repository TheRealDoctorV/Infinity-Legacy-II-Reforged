ServerEvents.recipes(event => {
  event.remove({ id: 'oritech:crafting/catalyst_alt' })
  event.remove({ id: 'oritech:crafting/catalyst' })
  event.remove({ id: 'oritech:crafting/enchanter' })

  event.remove({ id: 'oritech:refinery/oilalt' })
  event.remove({ id: 'oritech:refinery/oilbase' })

  event.custom({
    "type": "oritech:refinery",
    "fluidInput": {
      "amount": 1000,
      "fluid": "#c:crude_oil"
    },
    "fluidOutputs": [
      {
        "amount": 500,
        "fluid": "oritech:still_heavy_oil"
      },
      {
        "amount": 250,
        "fluid": "oritech:still_naphtha"
      },
      {
        "amount": 250,
        "fluid": "oritech:still_sulfuric_acid"
      }
    ],
    "ingredients": [],
    "results": [],
    "time": 120
  }).id('kubejs:oritech/refinery_oil_compatibility')

  event.custom({
    "type": "oritech:refinery",
    "fluidInput": {
      "amount": 1000,
      "fluid": "#c:crude_oil"
    },
    "fluidOutputs": [
      {
        "amount": 500,
        "fluid": "oritech:still_diesel"
      },
      {
        "amount": 500,
        "fluid": "oritech:still_naphtha"
      },
      {
        "amount": 500,
        "fluid": "oritech:still_sulfuric_acid"
      }
    ],
    "ingredients": [
      {
        "item": "oritech:clay_catalyst_beads"
      }
    ],
    "results": [],
    "time": 120
  }).id('kubejs:oritech/refinery_oil_compatibility_catalyst')
})
