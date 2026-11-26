// Extend TaCZ's native interaction tag. The block still handles the normal use action.
ServerEvents.tags('block', function (event) {
  const MenuProvider = Java.loadClass('net.minecraft.world.MenuProvider')
  const CraftingTable = Java.loadClass('net.minecraft.world.level.block.CraftingTableBlock')
  const Door = Java.loadClass('net.minecraft.world.level.block.DoorBlock')
  const FenceGate = Java.loadClass('net.minecraft.world.level.block.FenceGateBlock')
  const Button = Java.loadClass('net.minecraft.world.level.block.ButtonBlock')
  const Lever = Java.loadClass('net.minecraft.world.level.block.LeverBlock')
  const registry = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries').BLOCK
  const ids = []
  registry.keySet().forEach(id => {
    const block = registry.get(id)
    if (block instanceof Door) {
      if (block.type().canOpenByHand()) ids.push(String(id))
    } else if (String(id) === 'field_salvage:salvage_bench' ||
        block.defaultBlockState().hasBlockEntity() || block instanceof MenuProvider ||
        block instanceof CraftingTable || block instanceof FenceGate || block instanceof Button || block instanceof Lever) {
      ids.push(String(id))
    }
  })
  event.add('tacz:interact_key/whitelist', ids)
  console.info('[Reforged F] Added ' + ids.length + ' block IDs to the TaCZ interaction tag.')
})
