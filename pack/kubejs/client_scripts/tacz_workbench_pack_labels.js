// Validate the client resource overrides against TaCZ's actual pack-panel dimensions.
// Complete original metadata and credits remain in the untouched gunpack archives.
(function () {
  var MinecraftClient = Java.loadClass('net.minecraft.client.Minecraft');
  var GunSmithScreen = Java.loadClass('com.tacz.guns.client.gui.GunSmithTableScreen');
  var Assets = Java.loadClass('com.tacz.guns.client.resource.ClientAssetsManager');
  var Component = Java.loadClass('net.minecraft.network.chat.Component');
  var lastReload = -1;
  NativeEvents.onEvent('net.neoforged.neoforge.client.event.ScreenEvent$Render$Post', function (event) {
    if (!(event.getScreen() instanceof GunSmithScreen)) return;
    var reload = Assets.INSTANCE.getPackInfoReloadVersion();
    if (reload === lastReload) return;
    lastReload = reload;
    var font = MinecraftClient.getInstance().font;
    ['ccrp', 'expanded_arsenal'].forEach(function (namespace) {
      var info = Assets.INSTANCE.getPackInfo(namespace);
      if (info === null) return;
      var name = Component.translatable(info.getName());
      var titleWidth = font.width(name) * 0.75 + 2.5 + font.width('v' + info.getVersion()) * 0.5;
      var names = [];
      for (var i = 0; i < info.getAuthors().size(); i++) names.push(String(info.getAuthors().get(i)));
      var authors = Component.translatable('gui.tacz.gun_smith_table.authors').append(names.join(', '));
      var authorWidth = font.width(authors) * 0.5;
      console.info('[TaCZ Workbench Labels] ' + namespace + ': title=' + titleWidth
        + '/123, authors=' + authorWidth + '/123 GUI pixels; fits=' + (titleWidth <= 123 && authorWidth <= 123));
    });
  });
})();
