// Infinity Legacy II: compact tooltips only inside TaCZ's workbench; Shift shows details.
// Client-only; no changes to item data, recipes, global GUI scale or JEI.
(function () {
  var MinecraftClient = Java.loadClass('net.minecraft.client.Minecraft');
  var GunSmithScreen = Java.loadClass('com.tacz.guns.client.gui.GunSmithTableScreen');
  var TooltipBackground = Java.loadClass('net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil');
  var ClientHooks = Java.loadClass('net.neoforged.neoforge.client.ClientHooks');
  var Screen = Java.loadClass('net.minecraft.client.gui.screens.Screen');
  var GunTooltip = Java.loadClass('com.tacz.guns.client.tooltip.ClientGunTooltip');
  var GunTooltipData = Java.loadClass('com.tacz.guns.inventory.tooltip.GunTooltip');
  var AttachmentTooltipData = Java.loadClass('com.tacz.guns.inventory.tooltip.AttachmentItemTooltip');
  var TimelessAPI = Java.loadClass('com.tacz.guns.api.TimelessAPI');
  var DataComponents = Java.loadClass('net.minecraft.core.component.DataComponents');
  var CustomData = Java.loadClass('net.minecraft.world.item.component.CustomData');
  var TooltipComponent = Java.loadClass('net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent');
  var Component = Java.loadClass('net.minecraft.network.chat.Component');
  var ArrayList = Java.loadClass('java.util.ArrayList');
  var tooltipScale = 0.75;
  var failed = false;
  var logged = false;
  var compactLogged = false;
  var shiftLogged = false;
  var attachmentLogged = false;

  function compactAttachmentTooltip(original, stack) {
    var source = stack.getTooltipImage().orElse(null);
    if (!(source instanceof AttachmentTooltipData) || Screen.hasShiftDown()) return original;
    var index = TimelessAPI.getClientAttachmentIndex(source.getAttachmentId()).orElse(null);
    if (index === null) return original;
    var font = MinecraftClient.getInstance().font;
    var result = new ArrayList();
    // Wrap names and summaries to a fixed width; never include pack lore in compact mode.
    function add(component, maxLines) {
      var lines = font.split(component, 230);
      for (var i = 0; i < lines.size() && i < maxLines; i++) result.add(TooltipComponent.create(lines.get(i)));
    }
    add(stack.getHoverName(), 2);
    var type = String(source.getType()).toLowerCase();
    add(Component.literal('Type: ').append(Component.translatable('tacz.type.' + type + '.name')), 1);
    var data = index.getData();
    if (type === 'scope') {
      var zoom = index.getZoom();
      if (zoom !== null && zoom.length > 0) {
        var values = [];
        for (var z = 0; z < zoom.length; z++) values.push('x' + (Math.round(zoom[z] * 100) / 100));
        add(Component.literal('Zoom: ' + values.join(', ')), 2);
      }
      var features = [];
      if (index.hasRangefinder()) features.push('Rangefinder');
      if (index.hasImpactPrediction()) features.push('Fire control');
      if (index.getThermalImagingTooltipKey() !== null) features.push('Thermal');
      if (features.length > 0) add(Component.literal(features.join(' / ')), 1);
    } else if (type === 'extended_mag' && data.getExtendedMagLevel() > 0) {
      add(Component.literal('Magazine tier: ' + data.getExtendedMagLevel()), 1);
    }
    // Reuse native modifier labels/colours; retain at most four short stat lines.
    var statLines = 0;
    data.getModifier().forEach(function(key, property) {
      var stats = property.getComponents();
      if (stats === null) return;
      stats.forEach(function(component) {
        if (statLines >= 4) return;
        var text = String(component.getString());
        if (text.length === 0) return;
        add(component, 1);statLines++;
      });
    });
    add(Component.literal('Hold Shift for details / compatible guns'), 1);
    if (!attachmentLogged) {
      console.info('[TaCZ Workbench Tooltips] Compact attachments: type, zoom/tier, up to four native stats; Shift restores all details.');
      attachmentLogged = true;
    }
    return result;
  }

  function compactGunTooltip(original, stack) {
    var gun = null;
    for (var i = 0; i < original.size(); i++) {
      if (original.get(i) instanceof GunTooltip) {
        gun = original.get(i);
        break;
      }
    }
    // Ammunition and ordinary ingredients keep their original content.
    if (gun === null) return compactAttachmentTooltip(original, stack);
    if (Screen.hasShiftDown()) {
      if (!shiftLogged) {
        console.info('[TaCZ Workbench Tooltips] Shift: full original gun details.');
        shiftLogged = true;
      }
      return original;
    }

    // Use TaCZ's public tooltip API on a disposable copy. The original item is untouched.
    // Hide all native sections except AMMO_INFO and BASE_INFO (ammo icon/name/count + level/type/damage), retaining TaCZ's
    // own calculations for attachments, projectiles, explosions and synced config.
    var source = stack.getTooltipImage().orElse(null);
    if (!(source instanceof GunTooltipData)) return original;
    var copy = stack.copy();
    var tag = copy.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    tag.putInt('HideFlags', tag.getInt('HideFlags') | 57);
    copy.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    var base = new GunTooltip(new GunTooltipData(copy, source.getIGun(), source.getAmmoId(), source.getGunIndex()));
    var result = new ArrayList();
    result.add(original.get(0)); // Preserve the original weapon name and rarity colour.
    result.add(base);
    result.add(TooltipComponent.create(Component.literal('Hold Shift for details').getVisualOrderText()));
    if (!compactLogged) {
      console.info('[TaCZ Workbench Tooltips] Compact gun tooltip: name, native ammo icon/name/count, level, type, damage; Shift restores details.');
      compactLogged = true;
    }
    return result;
  }

  NativeEvents.onEvent('net.neoforged.neoforge.client.event.RenderTooltipEvent$Pre', function (event) {
    if (failed) return;
    var screen = MinecraftClient.getInstance().screen;
    if (!(screen instanceof GunSmithScreen)) return;

    // The workbench is 344 x 186 GUI units. Exclude JEI and bookmarks outside it.
    var mouseX = event.getX();
    var mouseY = event.getY();
    var left = screen.getGuiLeft();
    var top = screen.getGuiTop();
    if (mouseX < left || mouseX >= left + 344 || mouseY < top || mouseY >= top + 186) return;

    var graphics = event.getGraphics();
    var pose = graphics.pose();
    var pushed = false;
    try {
      var components = compactGunTooltip(event.getComponents(), event.getItemStack());
      var count = components.size();
      if (count === 0) return;
      var font = event.getFont();
      var width = 0;
      var height = count === 1 ? -2 : 0;
      for (var i = 0; i < count; i++) {
        width = Math.max(width, components.get(i).getWidth(font));
        height += components.get(i).getHeight();
      }

      // Position using the final visible size, so the smaller box stays on screen.
      var position = event.getTooltipPositioner().positionTooltip(
        event.getScreenWidth(), event.getScreenHeight(), mouseX, mouseY,
        Math.ceil(width * tooltipScale), Math.ceil(height * tooltipScale));
      var x = position.x();
      var y = position.y();
      var colors = ClientHooks.onRenderTooltipColor(event.getItemStack(), graphics, x, y, font, components);

      // Follow vanilla's rendering order, reusing the original text and image components.
      graphics.flush();
      pose.pushPose();
      pushed = true;
      pose.translate(x, y, 0);
      pose.scale(tooltipScale, tooltipScale, 1);
      graphics.drawManaged(function () {
        TooltipBackground.renderTooltipBackground(graphics, 0, 0, width, height, 400,
          colors.getBackgroundStart(), colors.getBackgroundEnd(),
          colors.getBorderStart(), colors.getBorderEnd());
      });
      pose.translate(0, 0, 400);
      var offset = 0;
      for (var t = 0; t < count; t++) {
        var textPart = components.get(t);
        textPart.renderText(font, 0, offset, pose.last().pose(), graphics.bufferSource());
        offset += textPart.getHeight() + (t === 0 ? 2 : 0);
      }
      offset = 0;
      for (var p = 0; p < count; p++) {
        var imagePart = components.get(p);
        imagePart.renderImage(font, 0, offset, graphics);
        offset += imagePart.getHeight() + (p === 0 ? 2 : 0);
      }
      graphics.flush();
      event.setCanceled(true);
      if (!logged) {
        console.info('[TaCZ Workbench Tooltips] Rendered at 75%; outside-workbench tooltips unchanged.');
        logged = true;
      }
    } catch (error) {
      // Leave vanilla rendering enabled if this compatibility hook cannot run.
      failed = true;
      console.error('[TaCZ Workbench Tooltips] Using original tooltip after error: ' + error);
    } finally {
      if (pushed) pose.popPose();
    }
  });
  console.info('[TaCZ Workbench Tooltips] Loaded; scale=0.75, compact guns + Shift details, scope=workbench bounds.');
})();
