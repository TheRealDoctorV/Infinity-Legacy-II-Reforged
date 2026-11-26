// Infinity Legacy II - ammo crafting and unused caliber cleanup.
ServerEvents.recipes(function(event) {
  var disabledIds = [
    "ea:ammo/10mm", "ea:ammo/127x108", "ea:ammo/145x114", "ea:ammo/17hmr",
    "ea:ammo/20x102", "ea:ammo/22hornet", "ea:ammo/27kolibri", "ea:ammo/300winmag",
    "ea:ammo/3030win", "ea:ammo/338arc", "ea:ammo/338norma", "ea:ammo/357sig",
    "ea:ammo/366tkm", "ea:ammo/40sw", "ea:ammo/410bore", "ea:ammo/416barrett",
    "ea:ammo/44special", "ea:ammo/454casull", "ea:ammo/458hamr", "ea:ammo/458socom",
    "ea:ammo/458winmag", "ea:ammo/4g", "ea:ammo/50beowulf", "ea:ammo/50gi",
    "ea:ammo/556x30", "ea:ammo/58x21", "ea:ammo/602x41", "ea:ammo/65creedmoor",
    "ea:ammo/68tvcm", "ea:ammo/6arc", "ea:ammo/75fk", "ea:ammo/86blk",
    "ea:ammo/950jdj", "ea:ammo/9x21", "expanded_arsenal:ammo/45colt", "expanded_arsenal:ammo/9x22mmr"
  ];
  disabledIds.forEach(function(id) { event.remove({id: id}); });
  event.remove({id: 'ccrp:ammo_box/creative_ammo_box'});

  // Damage bands are <8, <13, <25, <45 and 45+. Use the median short-range
  // damage of compatible craftable guns, using installed alternate ammo data when higher.
  var profiles = [
  { count: 6, steel: 4, alloy: "mekanism:alloy_infused", alloyCount: 1, ammo: [
    "ccrp:40sw", "ccrp:47x43caseless", "ccrp:556x45_m855", "ccrp:556x45_sost",
    "daffas_arsenal:acp45", "daffas_arsenal:daffas_flechette", "daffas_arsenal:elektrikal", "ea:22lr",
    "ea:300blk", "ea:32acp", "ea:380auto", "ea:9x18",
    "tacz:46x30", "tacz:57x28", "tacz:58x42", "tacz:9mm",
    "tacz:thunder_cell"
  ] },
  { count: 4, steel: 6, alloy: "mekanism:alloy_infused", alloyCount: 2, ammo: [
    "ccrp:545x39_7n39", "ccrp:545x39_7n40", "ccrp:545x39_beans", "ccrp:545x39_bp",
    "ccrp:545x39_ps", "ccrp:556x45_m855a1", "ccrp:556x45_m855a2_f", "ccrp:556x45_m995",
    "ccrp:58x42_dbx95", "ccrp:58x42_dpb191", "ccrp:58x42_dvc12", "ccrp:58x42_dvx12",
    "ea:30mauser", "ea:792x33", "expanded_arsenal:30c", "expanded_arsenal:351wsl",
    "expanded_arsenal:38lc", "tacz:10mm", "tacz:22wmr", "tacz:300blk",
    "tacz:45acp", "tacz:545x39", "tacz:556x45", "tacz:68x51fury",
    "tacz:762x25", "tacz:762x39", "tacz:762x39copper", "tacz:763mauser",
    "tacz:9x39"
  ] },
  { count: 3, steel: 8, alloy: "mekanism:alloy_infused", alloyCount: 3, ammo: [
    "apdf:0950x38", "apdf:1163x39", "ccrp:44mag", "ccrp:65cm",
    "ccrp:68x51tvcm", "ccrp:762x51_m61", "ccrp:762x51_m80", "ccrp:762x51_m948_slap",
    "ccrp:762x51_m993", "daffas_arsenal:water", "ea:44magnum", "ea:9x39",
    "expanded_arsenal:303", "expanded_arsenal:38special", "expanded_arsenal:44_40", "expanded_arsenal:455web",
    "expanded_arsenal:762r", "tacz:308", "tacz:30_06", "tacz:357mag",
    "tacz:410_bore", "tacz:50ae", "tacz:762x54"
  ] },
  { count: 2, steel: 12, alloy: "mekanism:alloy_reinforced", alloyCount: 2, ammo: [
    "ccrp:127x55", "ccrp:300wm", "classicr:357mag_snakeshot", "ea:127x55",
    "ea:20g", "expanded_arsenal:65x55", "tacz:12g", "tacz:45_70",
    "tacz:500mag", "tacz:792x57"
  ] },
  { count: 1, steel: 16, alloy: "mekanism:alloy_reinforced", alloyCount: 4, ammo: [
    "ccrp:195x55", "daffas_arsenal:500", "daffas_arsenal:daffas_40mm", "ea:10g",
    "ea:408cheytac", "expanded_arsenal:700ne", "tacz:338", "tacz:40mm",
    "tacz:416barrett", "tacz:50bmg", "tacz:rpg_rocket"
  ] }
  ];
  var prices = {};
  profiles.forEach(function(profile) {
    profile.ammo.forEach(function(id) { prices[id] = profile; });
  });

  function applyPrice(recipe, price) {
    recipe.result.count = Math.min(recipe.result.count || 1, price.count);
    // Four times the previous cartridge yield; rocket/grenade batches keep their balance.
    var fixedYield = ['tacz:rpg_rocket', 'tacz:40mm', 'daffas_arsenal:daffas_40mm'];
    if (fixedYield.indexOf(recipe.result.id) < 0) recipe.result.count *= 4;
    recipe.materials.push({item: {item: 'alltheores:steel_ingot'}, count: price.steel});
    recipe.materials.push({item: {item: price.alloy}, count: price.alloyCount});
    return recipe;
  }

  var updated = [];
  event.forEachRecipe({type: 'tacz:gun_smith_table_crafting'}, function(entry) {
    var id = String(entry.id);
    if (id.indexOf('zugzwang:') === 0 || disabledIds.indexOf(id) >= 0) return;
    var recipe = JSON.parse(entry.json.toString());
    if (!recipe.result || recipe.result.type !== 'ammo') return;
    var price = prices[recipe.result.id];
    if (!price) return;
    // Currency-only vendor recipes are removed by the gun balance script.
    var currencyOnly = recipe.materials.every(function(material) {
      var item = material.item;
      return item.item === 'minecraft:emerald' || item.item === 'minecraft:emerald_block' ||
        item.tag === 'c:gems/emerald' || item.tag === 'c:storage_blocks/emerald';
    });
    if (!currencyOnly) updated.push({id: id, recipe: applyPrice(recipe, price)});
  });
  updated.forEach(function(entry) {
    event.remove({id: entry.id});
    event.custom(entry.recipe).id(entry.id);
  });

  // C96 uses .30 Mauser, which Endless Ammo omits from its workbench.
  var mauser = {
    type: 'tacz:gun_smith_table_crafting',
    materials: [
      {item: {tag: 'c:ingots/copper'}, count: 10},
      {item: {tag: 'c:gunpowders'}, count: 2}
    ],
    result: {type: 'ammo', id: 'ea:30mauser', count: 50}
  };
  event.custom(applyPrice(mauser, prices['ea:30mauser'])).id('kubejs:tacz/ammo/30mauser');
  console.info('[TaCZ AMMO] Updated ' + updated.length + ' pack recipes and the .30 Mauser recipe; cartridge yield 4x, rockets/grenades and materials unchanged.');
});
