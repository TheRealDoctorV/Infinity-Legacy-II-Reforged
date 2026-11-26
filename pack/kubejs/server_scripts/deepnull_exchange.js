// Existing containers remain usable during the exchange period.
ServerEvents.recipes(event => event.remove({ mod: 'dankstorage' }))

ServerEvents.commandRegistry(event => {
  const Hand = Java.loadClass('net.minecraft.world.InteractionHand')
  const Data = Java.loadClass('net.minecraft.core.component.DataComponents')
  const Dank = Java.loadClass('tfar.dankstorage.item.DankItem')
  event.register(event.commands.literal('dankbytte').executes(ctx => {
    const player = ctx.source.getPlayerOrException()
    const old = player.getMainHandItem()
    const id = String(old.id)
    const tier = /^dankstorage:dank_([1-7])$/.exec(id)
    const dock = id === 'dankstorage:dock'
    if ((!tier && !dock) || old.count !== 1) {
      player.tell('Hold one old Dank or one empty Dank Dock in your main hand.')
      return 0
    }
    if (dock && (old.has(Data.BLOCK_ENTITY_DATA) || old.has(Data.CONTAINER))) {
      player.tell('Place the dock, remove its contents, then pick it up before exchanging it.')
      return 0
    }
    if (tier && Dank.getFrequency(old) >= 0) {
      let storage = Dank.getInventoryFrom(old, ctx.source.getServer())
      if (!storage || storage.getContents().stream().anyMatch(stack => !stack.isEmpty())) {
        player.tell('Empty the linked Dank inventory before exchanging it.')
        return 0
      }
    }
    const target = dock ? 'deepnullreforged:deepnull_dock' :
      'deepnullreforged:deep_null_' + Math.min(Number(tier[1]) - 1, 5)
    const replacement = Item.of(target)
    if (replacement.isEmpty()) return 0
    player.setItemInHand(Hand.MAIN_HAND, replacement)
    player.tell('Exchanged for ' + replacement.getHoverName().getString() + '.')
    return 1
  }))
})
