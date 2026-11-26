// Only unused TaCZ ammo variants are hidden; gunpack data and existing stacks remain intact.
// KubeJS 2101.7.2: removeEntries(item).remove(function) wraps this as an ItemPredicate.
RecipeViewerEvents.removeEntries('item', function(event) {
 var hiddenAmmoIds = [
  "ea:10mm",
  "ea:127x108",
  "ea:145x114",
  "ea:17hmr",
  "ea:20x102",
  "ea:22hornet",
  "ea:27kolibri",
  "ea:300winmag",
  "ea:3030win",
  "ea:338arc",
  "ea:338norma",
  "ea:357sig",
  "ea:366magnum",
  "ea:366tkm",
  "ea:40sw",
  "ea:410bore",
  "ea:416barrett",
  "ea:44special",
  "ea:454casull",
  "ea:458hamr",
  "ea:458socom",
  "ea:458winmag",
  "ea:4g",
  "ea:50beowulf",
  "ea:50gi",
  "ea:556x30",
  "ea:58x21",
  "ea:602x41",
  "ea:65creedmoor",
  "ea:68tvcm",
  "ea:6arc",
  "ea:75fk",
  "ea:86blk",
  "ea:950jdj",
  "ea:9x21",
  "expanded_arsenal:45colt",
  "expanded_arsenal:9x22mmr"
];
 var customData = Java.loadClass('net.minecraft.core.component.DataComponents').CUSTOM_DATA;
 var seen = {};
 event.remove(function(stack) {
  if (String(stack.id) !== 'tacz:ammo') return false;
  var data = stack.get(customData);
  if (data === null) return false;
  var id = String(data.copyTag().getString('AmmoId'));
  if (hiddenAmmoIds.indexOf(id) < 0) return false;
  seen[id] = true;
  return true;
 });
 console.info('[TaCZ AMMO CLEANUP] JEI hidden_ammo_ids=' + Object.keys(seen).length + ' configured=37');
});
