ServerEvents.recipes(event => {
  event.remove({ output: 'rftoolsbuilder:scanner' })
  event.remove({ output: 'integrateddynamics:delay' })
  event.remove({ output: 'pneumaticcraft:redstone_module' })
  event.remove({ output: 'pneumaticcraft:thermostat_module' })
  event.remove({ output: 'oritech:enchanter_block' })
  event.remove({ output: 'oritech:enchantment_catalyst_block' })
  event.remove({ output: 'oritech:machine_redstone_addon' })
  event.remove({ output: 'oritech:tainted_refinery_block' })
})

BlockEvents.placed('rftoolsbuilder:scanner', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The RFTools Scanner is temporarily disabled to prevent critical server crashes.')
})

BlockEvents.placed('integrateddynamics:delay', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Integrated Dynamics Delay block is temporarily disabled to prevent critical server crashes.')
})

BlockEvents.placed('oritech:enchanter_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Enchanter is temporarily disabled to prevent critical server crashes.')
})

BlockEvents.placed('oritech:enchantment_catalyst_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Enchantment Catalyst is temporarily disabled.')
})

BlockEvents.placed('oritech:machine_redstone_addon', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Redstone Addon is temporarily disabled to prevent critical server crashes.')
})

BlockEvents.placed('oritech:tainted_refinery_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Tainted Refinery is temporarily disabled to prevent critical server crashes.')
})

BlockEvents.rightClicked('rftoolsbuilder:scanner', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The RFTools Scanner is temporarily disabled.')
})

BlockEvents.rightClicked('integrateddynamics:delay', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Integrated Dynamics Delay block is temporarily disabled.')
})

BlockEvents.rightClicked('oritech:enchanter_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Enchanter is temporarily disabled.')
})

BlockEvents.rightClicked('oritech:enchantment_catalyst_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Enchantment Catalyst is temporarily disabled.')
})

BlockEvents.rightClicked('oritech:machine_redstone_addon', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Redstone Addon is temporarily disabled.')
})

BlockEvents.rightClicked('oritech:tainted_refinery_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Tainted Refinery is temporarily disabled.')
})

ItemEvents.rightClicked('rftoolsbuilder:scanner', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The RFTools Scanner is temporarily disabled to prevent critical server crashes.')
})

ItemEvents.rightClicked('integrateddynamics:delay', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Integrated Dynamics Delay block is temporarily disabled to prevent critical server crashes.')
})

ItemEvents.rightClicked('pneumaticcraft:redstone_module', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The PneumaticCraft Redstone Module is temporarily disabled to prevent critical server crashes.')
})

ItemEvents.rightClicked('pneumaticcraft:thermostat_module', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The PneumaticCraft Thermostat Module is temporarily disabled to prevent critical server crashes.')
})

ItemEvents.rightClicked('oritech:enchanter_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Enchanter is temporarily disabled to prevent critical server crashes.')
})

ItemEvents.rightClicked('oritech:enchantment_catalyst_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Enchantment Catalyst is temporarily disabled.')
})

ItemEvents.rightClicked('oritech:machine_redstone_addon', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Redstone Addon is temporarily disabled to prevent critical server crashes.')
})

ItemEvents.rightClicked('oritech:tainted_refinery_block', event => {
  event.cancel()
  event.player.tell('§c[Infinity Legacy] The Oritech Tainted Refinery is temporarily disabled to prevent critical server crashes.')
})

try {
  let ChannelAttributes = Java.loadClass('net.neoforged.neoforge.network.registration.ChannelAttributes')
  let NetworkPayloadSetup = Java.loadClass('net.neoforged.neoforge.network.registration.NetworkPayloadSetup')
  let NetworkChannel = Java.loadClass('net.neoforged.neoforge.network.registration.NetworkChannel')
  let ConnectionProtocol = Java.loadClass('net.minecraft.network.ConnectionProtocol')
  let ResourceLocation = Java.loadClass('net.minecraft.resources.ResourceLocation')
  let ConcurrentHashMap = Java.loadClass('java.util.concurrent.ConcurrentHashMap')
  let EquipmentSlot = Java.loadClass('net.minecraft.world.entity.EquipmentSlot')

  let DimensionalElytraplate = null
  let EnumElytraSetting = null
  try {
    DimensionalElytraplate = Java.loadClass('com.tcn.dimensionalpocketsii.core.item.armour.DimensionalElytraplate')
    EnumElytraSetting = Java.loadClass('com.tcn.dimensionalpocketsii.core.item.armour.EnumElytraSetting')
  } catch (ignore) {}

  let DP_DIM_CHANGE = ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_dimension_change')
  let DP_TOME_UPDATE = ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_tome_update')
  let DP_ELYTRA_PACKETS = [
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_open_connector'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_open_enderchest'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_open_settings'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_settings_change'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_shift'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_tag_update'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_ui_help'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_ui_mode'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_use_energy'),
    ResourceLocation.fromNamespaceAndPath('dimensionalpocketsii', 'packet_elytraplate_use_firework')
  ]

  let AV_SET_TIME = ResourceLocation.fromNamespaceAndPath('avaritia', 'c2s_set_time')
  let AV_MENU_PACKETS = [
    ResourceLocation.fromNamespaceAndPath('avaritia', 'c2s_compressor_eject'),
    ResourceLocation.fromNamespaceAndPath('avaritia', 'c2s_compressor_lock'),
    ResourceLocation.fromNamespaceAndPath('avaritia', 'c2s_side_config')
  ]

  let SAVED_CHANNELS = new ConcurrentHashMap()
  SAVED_CHANNELS.put(DP_DIM_CHANGE, new NetworkChannel(DP_DIM_CHANGE, '1'))
  SAVED_CHANNELS.put(DP_TOME_UPDATE, new NetworkChannel(DP_TOME_UPDATE, '1'))
  for (let i = 0; i < DP_ELYTRA_PACKETS.length; i++) {
    let rl = DP_ELYTRA_PACKETS[i]
    SAVED_CHANNELS.put(rl, new NetworkChannel(rl, '1'))
  }
  SAVED_CHANNELS.put(AV_SET_TIME, new NetworkChannel(AV_SET_TIME, '1.3'))
  for (let i = 0; i < AV_MENU_PACKETS.length; i++) {
    let rl = AV_MENU_PACKETS[i]
    SAVED_CHANNELS.put(rl, new NetworkChannel(rl, '1.3'))
  }

  let toggleChannel = (playMap, rl, allow) => {
    if (allow) {
      if (!playMap.containsKey(rl)) {
        let ch = SAVED_CHANNELS.get(rl)
        if (ch != null) {
          playMap.put(rl, ch)
        }
      }
    } else {
      let existing = playMap.remove(rl)
      if (existing != null) {
        SAVED_CHANNELS.put(rl, existing)
      }
    }
  }

  let syncPlayerNetworkFirewall = (player) => {
    try {
      if (!player || player.level.isClientSide()) return
      let listener = player.connection
      if (!listener) return
      let conn = listener.getConnection()
      if (!conn) return
      let setup = ChannelAttributes.getPayloadSetup(conn)
      if (!setup) return

      let playMap = setup.getChannels(ConnectionProtocol.PLAY)
      if (!(playMap instanceof ConcurrentHashMap)) {
        let mutablePlay = new ConcurrentHashMap(playMap)
        let mutableProtocols = new ConcurrentHashMap(setup.channels())
        mutableProtocols.put(ConnectionProtocol.PLAY, mutablePlay)
        ChannelAttributes.setPayloadSetup(conn, new NetworkPayloadSetup(mutableProtocols))
        playMap = mutablePlay
      }

      let isOp = player.hasPermissions(2)

      let chestStack = player.getItemBySlot(EquipmentSlot.CHEST)
      let wearingElytraplate = chestStack && !chestStack.isEmpty() && chestStack.id == 'dimensionalpocketsii:dimensional_elytraplate'

      if (wearingElytraplate && DimensionalElytraplate != null && EnumElytraSetting != null) {
        if (!DimensionalElytraplate.getElytraSetting(chestStack, EnumElytraSetting.TELEPORT_TO_BLOCK)) {
          DimensionalElytraplate.addOrUpdateElytraSetting(chestStack, EnumElytraSetting.TELEPORT_TO_BLOCK, true)
        }
      }

      toggleChannel(playMap, DP_DIM_CHANGE, isOp)

      for (let i = 0; i < DP_ELYTRA_PACKETS.length; i++) {
        toggleChannel(playMap, DP_ELYTRA_PACKETS[i], isOp || wearingElytraplate)
      }

      let mainHandId = player.mainHandItem ? player.mainHandItem.id : ''
      let offHandId = player.offHandItem ? player.offHandItem.id : ''
      let holdingTome = mainHandId == 'dimensionalpocketsii:dimensional_tome' || offHandId == 'dimensionalpocketsii:dimensional_tome'
      toggleChannel(playMap, DP_TOME_UPDATE, isOp || holdingTome)

      let menuName = player.containerMenu ? player.containerMenu.getClass().getName() : ''
      let hasClock = mainHandId == 'avaritia:infinity_clock' || offHandId == 'avaritia:infinity_clock' || menuName == 'committee.nova.mods.avaritia.common.menu.InfinityClockMenu'
      toggleChannel(playMap, AV_SET_TIME, isOp || hasClock)

      let inAvaritiaMenu = menuName.startsWith('committee.nova.mods.avaritia.')
      for (let i = 0; i < AV_MENU_PACKETS.length; i++) {
        toggleChannel(playMap, AV_MENU_PACKETS[i], isOp || inAvaritiaMenu)
      }
    } catch (err) {}
  }

  PlayerEvents.loggedIn(event => {
    syncPlayerNetworkFirewall(event.player)
  })

  PlayerEvents.respawned(event => {
    syncPlayerNetworkFirewall(event.player)
  })

  PlayerEvents.inventoryOpened(event => {
    syncPlayerNetworkFirewall(event.player)
  })

  PlayerEvents.inventoryClosed(event => {
    syncPlayerNetworkFirewall(event.player)
  })

  PlayerEvents.inventoryChanged(event => {
    syncPlayerNetworkFirewall(event.player)
  })

  PlayerEvents.tick(event => {
    if (event.player.age % 10 == 0) {
      syncPlayerNetworkFirewall(event.player)
    }
  })
} catch (err) {}
