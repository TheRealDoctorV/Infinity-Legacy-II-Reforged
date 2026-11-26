// Read-only validation after recipes and item registries have loaded.
var iliiNov21Checked=false;
ServerEvents.tick(function(e) {
 if(iliiNov21Checked)return;iliiNov21Checked=true;
 e.server.scheduleInTicks(140,function(){
  var failures=0;
  function check(name,fn){try{fn();console.info('[ILII NOV21] PASS '+name);}catch(err){failures++;console.error('[ILII NOV21] FAIL '+name+' '+err);}}
  var ids=["ae2:terminal", "appliedhistory:dormant_me_logger", "appliedhistory:me_logger", "minecraft:furnace", "minecraft:paper", "minecraft:writable_book", "powahbeyondnitro:capacitor_aurion", "powahbeyondnitro:capacitor_oblivion", "powahbeyondnitro:capacitor_singularity", "powahbeyondnitro:capacitor_viberion", "powahbeyondnitro:crystal_aurion", "powahbeyondnitro:crystal_oblivion", "powahbeyondnitro:crystal_singularity", "powahbeyondnitro:crystal_viberion", "powahbeyondnitro:ender_gate_aurion", "powahbeyondnitro:ender_gate_oblivion", "powahbeyondnitro:ender_gate_singularity", "powahbeyondnitro:ender_gate_viberion", "powahbeyondnitro:energizing_rod_aurion", "powahbeyondnitro:energizing_rod_oblivion", "powahbeyondnitro:energizing_rod_singularity", "powahbeyondnitro:energizing_rod_viberion", "powahbeyondnitro:energy_cable_aurion", "powahbeyondnitro:energy_cable_oblivion", "powahbeyondnitro:energy_cable_singularity", "powahbeyondnitro:energy_cable_viberion", "powahbeyondnitro:energy_cell_aurion", "powahbeyondnitro:energy_cell_oblivion", "powahbeyondnitro:energy_cell_singularity", "powahbeyondnitro:energy_cell_viberion", "powahbeyondnitro:player_transmitter_singularity", "powahbeyondnitro:reactor_aurion", "powahbeyondnitro:reactor_oblivion", "powahbeyondnitro:reactor_singularity", "powahbeyondnitro:reactor_viberion", "thaumaturge:alembic", "thaumaturge:alumentum", "thaumaturge:arcane_bore", "thaumaturge:arcane_workbench", "thaumaturge:arcane_workbench_charger", "thaumaturge:brain_box", "thaumaturge:centrifuge", "thaumaturge:crucible", "thaumaturge:eldritch_eye", "thaumaturge:essentia_crystal", "thaumaturge:focal_manipulator", "thaumaturge:focus_1", "thaumaturge:goggles_revealing", "thaumaturge:golem", "thaumaturge:golem_bell", "thaumaturge:golem_builder", "thaumaturge:infusion_matrix", "thaumaturge:ingot_brass", "thaumaturge:ingot_thaumium", "thaumaturge:ingot_void", "thaumaturge:jar_normal", "thaumaturge:nitor_yellow", "thaumaturge:pedestal_arcane", "thaumaturge:recharge_pedestal", "thaumaturge:salis_mundus", "thaumaturge:scribing_tools", "thaumaturge:seal_fill", "thaumaturge:seal_pickup", "thaumaturge:smelter_basic", "thaumaturge:smelter_thaumium", "thaumaturge:table_wood", "thaumaturge:thaumometer", "thaumaturge:thaumonomicon", "thaumaturge:traveller_boots", "thaumaturge:tube", "thaumaturge:wand", "thaumaturge:wand_rod_greatwood", "thaumicenergistics_ce:alchemy_provider", "thaumicenergistics_ce:arcane_assembler", "thaumicenergistics_ce:arcane_crafting_terminal", "thaumicenergistics_ce:essentia_cell_1k", "thaumicenergistics_ce:essentia_terminal", "thaumicenergistics_ce:infusion_provider", "thaumicenergistics_ce:knowledge_inscriber", "thaumicenergistics_ce:mystic_circuit_board", "thaumicenergistics_ce:mystic_crystal", "thaumicenergistics_ce:mystic_processor", "thaumicenergistics_ce:thaumic_processor_press"];
  check('quest item registry ('+ids.length+')',function(){ids.forEach(function(id){if(Item.of(id).isEmpty())throw 'Missing '+id;});});
  var RL=Java.loadClass('net.minecraft.resources.ResourceLocation'),rm=e.server.getRecipeManager();
  var checks=[["kubejs:endgame/integrated_creative_core", "powahbeyondnitro:crystal_singularity", 8], ["crafttweaker:7ce59297-6a94-4feb-90ad-feeb6aea445a", "powahbeyondnitro:energy_cell_singularity", 1]];
  checks.forEach(function(c){check(c[0],function(){
   var holder=rm.byKey(RL.parse(c[0]));if(holder.isEmpty())throw 'Missing recipe';
   var n=0,it=Item.of(c[1]);holder.get().value().getIngredients().forEach(function(ing){if(ing.test(it))n++;});
   if(n!==c[2])throw 'Expected '+c[2]+' of '+c[1]+', got '+n;
  });});
  check('Ultimate Capacitor uses Singularity transmitter',function(){
   var found=false;
   rm.getRecipes().forEach(function(h){var r=h.value();
    if(String(r.getType()) !== 'powah:energizing')return;
    if(r.getResultItem(e.server.registryAccess()).id==='fragmentumneoforge:ultimatecapacitor'){
     r.getIngredients().forEach(function(i){if(i.test(Item.of('powahbeyondnitro:player_transmitter_singularity')))found=true;});
    }
   });if(!found)throw 'Updated energizing recipe missing';
  });
  console.info('[ILII NOV21] COMPLETE failures='+failures);
 });
});
