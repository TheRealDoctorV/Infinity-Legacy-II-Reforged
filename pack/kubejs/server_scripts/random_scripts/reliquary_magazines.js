ServerEvents.recipes(event => {

  const magazines = [
    { result: 'reliquary:magazines/neutral_magazine', bullet: 'reliquary:bullets/neutral_bullet' },
    { result: 'reliquary:magazines/exorcism_magazine', bullet: 'reliquary:bullets/exorcism_bullet' },
    { result: 'reliquary:magazines/blaze_magazine', bullet: 'reliquary:bullets/blaze_bullet' },
    { result: 'reliquary:magazines/ender_magazine', bullet: 'reliquary:bullets/ender_bullet' },
    { result: 'reliquary:magazines/concussive_magazine', bullet: 'reliquary:bullets/concussive_bullet' },
    { result: 'reliquary:magazines/buster_magazine', bullet: 'reliquary:bullets/buster_bullet' },
    { result: 'reliquary:magazines/seeker_magazine', bullet: 'reliquary:bullets/seeker_bullet' },
    { result: 'reliquary:magazines/sand_magazine', bullet: 'reliquary:bullets/sand_bullet' },
    { result: 'reliquary:magazines/storm_magazine', bullet: 'reliquary:bullets/storm_bullet' }
  ]

  magazines.forEach(mag => {
    event.shaped(mag.result, [
      'BBB',
      'BMB',
      'BBB'
    ], {
      B: mag.bullet,
      M: 'reliquary:magazines/empty_magazine'
    }).id(`kubejs:reliquary/crafting/${mag.result.split(':')[1]}`)
  })
})
