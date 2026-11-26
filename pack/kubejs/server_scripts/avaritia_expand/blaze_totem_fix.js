PlayerEvents.loggedIn(event => {
  let player = event.player
  let inv = player.inventory
  let replaced = 0
  for (let i = 0; i < inv.containerSize; i++) {
    let stack = inv.getItem(i)
    if (!stack || stack.empty) continue
    if (stack.id == 'avaritia_expand:blaze_totem') {
      let count = stack.count
      inv.setItem(i, Item.of('minecraft:totem_of_undying', count))
      replaced += count
    }
  }
  if (replaced > 0) {
    player.tell('§c[Infinity Legacy] The Avaritia Expand Blaze Totem has been disabled due to a critical multiplayer duplication exploit and was replaced with a Totem of Undying.')
  }
})

PlayerEvents.inventoryChanged('avaritia_expand:blaze_totem', event => {
  let player = event.player
  let count = event.item.count
  let slot = event.slot
  if (slot >= 0) {
    player.inventory.setItem(slot, Item.of('minecraft:totem_of_undying', count))
  } else {
    player.inventory.clear('avaritia_expand:blaze_totem')
    player.give(Item.of('minecraft:totem_of_undying', count))
  }
  player.tell('§c[Infinity Legacy] The Avaritia Expand Blaze Totem has been disabled due to a critical multiplayer duplication exploit and was replaced with a Totem of Undying.')
})

ItemEvents.rightClicked('avaritia_expand:blaze_totem', event => {
  let player = event.player
  event.item.count = 0
  player.give(Item.of('minecraft:totem_of_undying', 1))
  player.tell('§c[Infinity Legacy] The Avaritia Expand Blaze Totem has been disabled due to a critical multiplayer duplication exploit and was replaced with a Totem of Undying.')
  event.cancel()
})
