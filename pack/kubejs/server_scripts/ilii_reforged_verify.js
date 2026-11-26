// Read-only checks of the loaded recipes; no world changes or item grants.
var iliiReforgedChecked=false;
ServerEvents.tick(function(e) {
 if(iliiReforgedChecked)return;iliiReforgedChecked=true;
 e.server.scheduleInTicks(140,function(){
  var failures=0, rm=e.server.getRecipeManager();
  var registries=Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
  function check(name,fn){try{fn();console.info('[ILII REFORGED] PASS '+name);}catch(err){failures++;console.error('[ILII REFORGED] FAIL '+name+' '+err);}}
  function recipe(output,type){
   var found=[];
   rm.getRecipes().forEach(function(h){var r=h.value();
    if(String(registries.RECIPE_TYPE.getKey(r.getType()))===type && String(r.getResultItem(e.server.registryAccess()).id)===output)found.push(r);
   });
   if(found.length!==1)throw 'Expected one '+output+' recipe, got '+found.length;
   return found[0];
  }
  function ingredients(r,ids){
   var actual=r.getIngredients();if(actual.size()!==ids.length)throw 'Wrong ingredient count: '+actual.size();
   ids.forEach(function(id){var n=0;actual.forEach(function(i){if(i.test(Item.of(id)))n++;});if(n!==1)throw id+' matches '+n+' slots';});
  }
  check('Aura Forge Heart requires native Voidseers Pearl',function(){
   ingredients(recipe('fragmentumneoforge:auraforgeheart','occultism:ritual'),[
    'projectexpansion:orange_matter','thaumaturge:voidseer_charm','ufo:dust_cryotheum',
    'mysticalagradditions:awakened_draconium_crux','ars_elemental:water_focus',
    'create_enchantment_industry:super_experience_nugget','kubejs:allthemodium_alloy',
    'forbidden_arcanus:smelter_prism','cataclysm:ignitium_ingot','avaritia:star_fuel',
    'projectexpansion:cyan_matter','avaritia:blaze_cube']);
  });
  check('Ultimate Capacitor requires two Singularity machines',function(){
   ingredients(recipe('fragmentumneoforge:ultimatecapacitor','powah:energizing'),[
    'kubejs:capacitor_cover','projectexpansion:compact_sun','allthecompressed:nitro_crystal_block_3x',
    'powahbeyondnitro:energy_cell_singularity','jdttimeaccelerators:timeacceleratort2',
    'powahbeyondnitro:player_transmitter_singularity']);
  });
  check('Native endgame items and recipes remain available',function(){
   ['thaumaturge:voidseer_charm','thaumaturge:primordial_pearl','powahbeyondnitro:energy_cell_singularity'].forEach(function(id){if(Item.of(id).isEmpty())throw 'Missing item '+id;});
   var RL=Java.loadClass('net.minecraft.resources.ResourceLocation');
   ['thaumaturge:infusion/voidseer_charm','powahbeyondnitro:crafting/energy_cell_singularity'].forEach(function(id){if(rm.byKey(RL.parse(id)).isEmpty())throw 'Missing recipe '+id;});
  });
  console.info('[ILII REFORGED] COMPLETE failures='+failures);
 });
});
