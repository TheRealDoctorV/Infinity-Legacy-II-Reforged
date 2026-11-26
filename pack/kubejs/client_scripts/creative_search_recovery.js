// Infinity Legacy II: repair a missing vanilla creative search index when opening Creative.
// Uses the current search-tab items, preserving existing item visibility and JEI filters.
(function () {
  var Minecraft = Java.loadClass('net.minecraft.client.Minecraft');
  var CreativeScreen = Java.loadClass('net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen');
  var Registries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
  var RL = Java.loadClass('net.minecraft.resources.ResourceLocation');
  var SearchRegistry = Java.loadClass('net.neoforged.neoforge.client.CreativeModeTabSearchRegistry');
  var List = Java.loadClass('java.util.ArrayList');
  NativeEvents.onEvent('net.neoforged.neoforge.client.event.ScreenEvent$Init$Post', function (event) {
    if (!(event.getScreen() instanceof CreativeScreen)) return;
    var mc = Minecraft.getInstance(), connection = mc.getConnection();
    if (connection === null || mc.level === null) return;
    try {
      var tab = Registries.CREATIVE_MODE_TAB.get(RL.parse('minecraft:search'));
      var items = new List(tab.getDisplayItems());
      var containsStone = false;
      items.forEach(function (stack) { if (String(Registries.ITEM.getKey(stack.getItem())) === 'minecraft:stone') containsStone = true; });
      if (!containsStone) {
        console.warn('[CREATIVE SEARCH] search tab lacks stone: items=' + items.size());
        return;
      }
      var trees = connection.searchTrees();
      var nameKey = SearchRegistry.getNameSearchKey(tab);
      var before = trees.creativeNameSearch(nameKey).search('minecraft:stone').size();
      console.info('[CREATIVE SEARCH] opened: items=' + items.size() + ', stone=' + before
        + ', time=' + trees.creativeNameSearch(nameKey).search('time').size());
      if (before !== 0) return;
      trees.updateCreativeTooltips(mc.level.registryAccess(), items, nameKey);
      trees.updateCreativeTags(items, SearchRegistry.getTagSearchKey(tab));
      var after = trees.creativeNameSearch(nameKey).search('minecraft:stone').size();
      console.info('[CREATIVE SEARCH] rebuilt missing index: items=' + items.size() + ', stone before=' + before + ', after=' + after);
    } catch (err) { console.error('[CREATIVE SEARCH] repair failed: ' + err); }
  });
})();
