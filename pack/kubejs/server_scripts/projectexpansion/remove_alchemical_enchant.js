PlayerEvents.tick(event => {
  let player = event.player
  if (player.age % 20 != 0) return
  let items = [player.mainHandItem, player.offHandItem]
  for (let item of items) {
    if (!item || item.empty) continue
    let enchantments = item.enchantments
    if (enchantments) {
      for (let entry of enchantments.entrySet()) {
        if (entry.key.is('projectexpansion:alchemical_collection')) {
          item.enchant('projectexpansion:alchemical_collection', 0)
          player.tell('§c[Infinity Legacy] The Alchemical Collection enchantment has been disabled due to causing server crashes.')
          break
        }
      }
    }
  }
})
