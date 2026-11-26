RecipeViewerEvents.removeEntries('item', function(event) {
  event.remove(function(stack) {
    var id = String(stack.id);
    return id.indexOf('shodscreatetacz:') === 0 || id.indexOf('reforged_ammo_automation:') === 0;
  });
});
