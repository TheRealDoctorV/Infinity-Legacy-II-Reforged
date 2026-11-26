// Keep one appearance for each functional tier. Existing placed pots retain their registry IDs.
// RecipeViewerEvents is a common event in KubeJS 2101: the server syncs these hides to clients.
var reforgedUnusedBasePots = /^botanypots:(?!terracotta_(?:hopper_)?botany_pot$).*_botany_pot$/;
var reforgedUnusedTierPots = /^botanypotstiers:(?!(?:elite|ultra|mega)_terracotta_(?:hopper_)?botany_pot$).*_botany_pot$/;
var reforgedPotTags = ['botanypots:botany_pots'];
['regular', 'elite', 'ultra', 'mega'].forEach(function(tier) {
  reforgedPotTags.push('botanypotstiers:' + tier + '_botany_pots');
  reforgedPotTags.push('botanypotstiers:' + tier + '_hopper_botany_pots');
});

ServerEvents.recipes(function(event) {
  event.remove({output: reforgedUnusedBasePots});
  event.remove({output: reforgedUnusedTierPots});
});

ServerEvents.tags('item', function(event) {
  reforgedPotTags.forEach(function(tag) {
    event.remove(tag, reforgedUnusedBasePots);
    event.remove(tag, reforgedUnusedTierPots);
  });
});

RecipeViewerEvents.removeEntries('item', function(event) {
  event.remove(reforgedUnusedBasePots);
  event.remove(reforgedUnusedTierPots);
});

// One read-only check after reload, including the recipe-viewer data sent to connected clients.
var reforgedPotSelectionChecked = false;
ServerEvents.tick(function(event) {
  if (reforgedPotSelectionChecked) return;
  reforgedPotSelectionChecked = true;
  var server = event.server;
  server.scheduleInTicks(100, function() {
    try {
      var registry = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
      var viewer = Java.loadClass('dev.latvian.mods.kubejs.recipe.viewer.server.RecipeViewerData').collect();
      var kept = ['botanypots:terracotta_botany_pot', 'botanypots:terracotta_hopper_botany_pot'];
      ['elite', 'ultra', 'mega'].forEach(function(tier) {
        kept.push('botanypotstiers:' + tier + '_terracotta_botany_pot');
        kept.push('botanypotstiers:' + tier + '_terracotta_hopper_botany_pot');
        kept.push('botanypotstiers:' + tier + '_upgrade');
      });
      [1, 2, 3].forEach(function(tier) { kept.push('powerpots:power_pot_' + tier); });
      var recipeCounts = {}, unwantedRecipes = 0, hidden = {}, hiddenCount = 0;
      server.getRecipeManager().getRecipes().forEach(function(holder) {
        // Scope the audit to these addons; unrelated dynamic spell recipes have overloaded APIs.
        if (!/^(botanypots|botanypotstiers|powerpots|reforged):/.test(String(holder.id()))) return;
        var stack = holder.value().getResultItem(server.registryAccess());
        var id = String(registry.ITEM.getKey(stack.getItem()));
        recipeCounts[id] = (recipeCounts[id] || 0) + 1;
        if (reforgedUnusedBasePots.test(id) || reforgedUnusedTierPots.test(id)) unwantedRecipes++;
      });
      viewer.itemData().removedEntries().forEach(function(ingredient) {
        ingredient.stacks.forEach(function(stack) {
          var id = String(registry.ITEM.getKey(stack.getItem()));
          if (!hidden[id] && (reforgedUnusedBasePots.test(id) || reforgedUnusedTierPots.test(id))) hiddenCount++;
          hidden[id] = true;
        });
      });
      kept.forEach(function(id) {
        if (!recipeCounts[id]) throw 'Missing retained recipe: ' + id;
        if (hidden[id]) throw 'Retained item hidden: ' + id;
      });
      if (unwantedRecipes !== 0) throw 'Unwanted pot recipes remain: ' + unwantedRecipes;
      if (hiddenCount !== 724) throw 'Expected 724 unused variants hidden, got ' + hiddenCount;
      reforgedPotTags.forEach(function(tag) {
        Ingredient.of('#' + tag).stacks.forEach(function(stack) {
          var id = String(registry.ITEM.getKey(stack.getItem()));
          if (reforgedUnusedBasePots.test(id) || reforgedUnusedTierPots.test(id)) throw 'Unused pot still in ' + tag;
        });
      });
      console.info('[REFORGED POTS] PASS: 724 unused variants hidden; 0 unwanted crafting recipes; 11 functional pots and 3 upgrade items retain recipes; ingredient tags clean.');
    } catch (error) {
      console.error('[REFORGED POTS] FAIL: ' + error);
    }
  });
});
