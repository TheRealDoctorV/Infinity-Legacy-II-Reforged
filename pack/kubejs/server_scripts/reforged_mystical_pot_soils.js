// IL2:Reforged - align ordinary Mystical crops with dirt/farmland in pots.
// The companion config disables tier-only soils. Preserve explicit crux gates:
// upstream treats crux as an OR alternative, so use the crux itself as pot soil.
// Read native properties each reload to retain configured growth, drops and yields.
ServerEvents.recipes(function(event) {
  var MA = Java.loadClass('com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI');
  var MysticalCrop = Java.loadClass('net.darkhax.botanypotsmystical.common.impl.data.recipe.crop.MysticalCrop');
  var BasicCrop = Java.loadClass('net.darkhax.botanypots.common.impl.data.recipe.crop.BasicCrop');
  var Registry = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
  var RL = Java.loadClass('net.minecraft.resources.ResourceLocation');
  var existingSeeds = {};
  var existingSoils = {};
  var protectedCount = 0;
  var addedCount = 0;
  var soilCount = 0;

  event.forEachRecipe({type: 'botanypots:block_derived_soil'}, function(recipe) {
    var data = recipe.json;
    if (data.has('block')) existingSoils[String(data.get('block').getAsString())] = true;
  });

  function nativeJson(nativeCrop) {
    var encoded = BasicCrop.CODEC.codec().encodeStart(event.ops.json(), nativeCrop).getOrThrow();
    var data = JSON.parse(String(encoded));
    data.type = 'botanypots:crop';
    return data;
  }

  function enforceCrux(data, crop) {
    var crux = crop.getCruxBlock();
    if (crux == null) return false;
    var blockId = String(Registry.BLOCK.getKey(crux));
    if (blockId === 'minecraft:air') throw new Error('Invalid crux for ' + crop.getId());
    data.soil = {item: blockId};
    if (!existingSoils[blockId]) {
      event.custom({type: 'botanypots:block_derived_soil', block: blockId, growth_modifier: 0, yield_modifier: 0})
        .id('reforged:botany/crux_soil/' + blockId.replace(':', '/'));
      existingSoils[blockId] = true;
      soilCount++;
    }
    return true;
  }

  // Include existing explicit recipes so they are never duplicated or replaced
  // by a generic recipe that might remove a catalyst/function/predicate.
  event.forEachRecipe({type: 'botanypots:crop'}, function(recipe) {
    var nativeCrop = recipe.getOriginalRecipe();
    if (nativeCrop == null) return;
    nativeCrop.getBasicProperties().input().getItems().forEach(function(stack) {
      existingSeeds[String(Registry.ITEM.getKey(stack.getItem()))] = true;
    });
  });

  event.forEachRecipe({type: 'botanypotsmystical:mystical_crop'}, function(recipe) {
    var cropId = String(recipe.json.get('crop_id').getAsString());
    var crop = MA.getCropRegistry().getCropById(RL.parse(cropId));
    if (crop == null || !crop.isEnabled()) return;
    existingSeeds[String(Registry.ITEM.getKey(crop.getSeedsItem()))] = true;
    if (crop.getCruxBlock() != null) {
      var data = nativeJson(recipe.getOriginalRecipe());
      enforceCrux(data, crop);
      var id = recipe.getId();
      recipe.remove();
      event.custom(data).id(id);
      protectedCount++;
    }
  });

  // Mystical Customization crops do not automatically get pot recipes.
  // Supply only missing enabled crops; keep all pre-existing custom recipes.
  MA.getCropRegistry().getCrops().forEach(function(crop) {
    if (!crop.isEnabled()) return;
    var seed = crop.getSeedsItem();
    if (seed == null) return;
    var seedId = String(Registry.ITEM.getKey(seed));
    if (seedId === 'minecraft:air' || existingSeeds[seedId]) return;
    var data = nativeJson(new MysticalCrop(crop.getId()));
    if (enforceCrux(data, crop)) protectedCount++;
    event.custom(data).id('reforged:botany/missing_crop/' + String(crop.getId()).replace(':', '/'));
    existingSeeds[seedId] = true;
    addedCount++;
  });
  // Dirt, farmland and crux are requirements/appearance only. Neither speed nor
  // yield comes from soil. Pot upgrades and crop base growth times remain intact.
  var normalizedSoils = 0;
  event.forEachRecipe({or: [{type: 'botanypots:block_derived_soil'}, {type: 'botanypots:soil'}]}, function(recipe) {
    recipe.merge({growth_modifier: 0, yield_modifier: 0});
    normalizedSoils++;
  });
  console.info('[IL2 BOTANY SOILS] ' + protectedCount + ' crux recipes protected; ' + addedCount + ' missing crop recipes added; ' + soilCount + ' crux soils added; ' + normalizedSoils + ' soils have zero speed/yield bonus.');
});
