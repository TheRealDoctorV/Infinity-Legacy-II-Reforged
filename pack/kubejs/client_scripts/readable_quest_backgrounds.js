// Infinity Legacy II readable quest backgrounds, 2026-11-16.
// Cosmetic, client-only. No recipes, quests, progress or server logic changed.
(function () {
  var ShaderRegistry = Java.loadClass('ru.hollowhorizon.additions.questing.registry.ModShaders');
  var ResourceId = Java.loadClass('net.minecraft.resources.ResourceLocation');
  var MinecraftClient = Java.loadClass('net.minecraft.client.Minecraft');
  var entries = ['technology', 'cosmos', 'nature', 'tacz'].map(function (name) {
    return {
      name: name,
      shaderId: ResourceId.fromNamespaceAndPath('legacy_readable', name),
      textureId: ResourceId.fromNamespaceAndPath('legacy_readable', 'textures/quests/' + name + '.png'),
      boundOnce: false
    };
  });
  var reportedError = false;
  ClientEvents.tick(function () {
    try {
      var qbMinecraft = MinecraftClient.getInstance();
      var textures = qbMinecraft.getTextureManager();
      entries.forEach(function (entry) {
        if (!ShaderRegistry.contains(entry.shaderId)) return;
        var shader = ShaderRegistry.get(entry.shaderId);
        shader.setSampler('QuestBackground', textures.getTexture(entry.textureId));
        if (!entry.boundOnce) console.info('[Quest Backgrounds] Bound ' + entry.name);
        entry.boundOnce = true;
      });
    } catch (error) {
      if (!reportedError) console.error('[Quest Backgrounds] Texture binding failed: ' + error);
      reportedError = true;
    }
  });
})();
