// Reforged: more loose cartridges from armed enemies. Reloadable server script.
// Simple Enemy keeps its existing drop chance; ordinary Bandits get a 50% ammo roll.
// Rockets/grenades, weapon drops, attachments and player inventories are untouched.
(() => {
  var Registries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
  var IGun = Java.loadClass('com.tacz.guns.api.item.IGun');
  var API = Java.loadClass('com.tacz.guns.api.TimelessAPI');
  var AmmoBuilder = Java.loadClass('com.tacz.guns.api.item.builder.AmmoItemBuilder');
  var ItemEntity = Java.loadClass('net.minecraft.world.entity.item.ItemEntity');
  var MIN_ROUNDS = 48;
  var MAX_ROUNDS = 96;
  var BANDIT_CHANCE = 0.5;

  function ordinaryAmmo(id) {
    return !/(rocket|grenade|missile|rpg|40mm|m203)/i.test(String(id));
  }

  function addStacks(event, template, count) {
    var mob = event.getEntity();
    var limit = Math.max(1, template.getMaxStackSize());
    while (count > 0) {
      var amount = Math.min(limit, count);
      var stack = template.copyWithCount(amount);
      var drop = new ItemEntity(mob.level, mob.getX(), mob.getY(), mob.getZ(), stack);
      drop.setDefaultPickUpDelay();
      event.getDrops().add(drop);
      count -= amount;
    }
  }

  var failed = false;
  NativeEvents.onEvent('lowest', 'net.neoforged.neoforge.event.entity.living.LivingDropsEvent', event => {
    if (failed) return;
    try {
    var mob = event.getEntity();
    var type = String(mob.type);
    var bandit = type.startsWith('tacz_bandits:');
    if (!bandit && !type.startsWith('simpleenemymod:')) return;

    var random = mob.getRandom();
    var drops = event.getDrops().toArray();
    var hasAmmo = false;
    for (var i = 0; i < drops.length; i++) {
      var drop = drops[i];
      var stack = drop.getItem();
      if (String(Registries.ITEM.getKey(stack.getItem())) !== 'tacz:ammo') continue;
      hasAmmo = true;
      if (!ordinaryAmmo(stack.getItem().getAmmoId(stack))) continue;
      var amount = Math.max(stack.getCount(), MIN_ROUNDS + random.nextInt(MAX_ROUNDS - MIN_ROUNDS + 1));
      var first = Math.min(amount, stack.getMaxStackSize());
      // Replace the tracked stack so clients receive the increased count as it spawns.
      drop.setItem(stack.copyWithCount(first));
      addStacks(event, stack, amount - first);
    }

    if (!bandit || hasAmmo || random.nextDouble() >= BANDIT_CHANCE) return;
    var weapon = mob.getMainHandItem();
    var gun = IGun.getIGunOrNull(weapon);
    if (gun === null) return;
    var index = API.getCommonGunIndex(gun.getGunId(weapon));
    if (index.isEmpty()) return;
    var ammoId = index.get().getGunData().getAmmoId();
    if (!ordinaryAmmo(ammoId) || API.getCommonAmmoIndex(ammoId).isEmpty()) return;
    var template = AmmoBuilder.create().setId(ammoId).setCount(1).build();
    if (template.isEmpty()) return;
    addStacks(event, template, MIN_ROUNDS + random.nextInt(MAX_ROUNDS - MIN_ROUNDS + 1));
    } catch (error) {
      // Native callbacks bypass KubeJS's usual event error boundary: never propagate to entity ticking.
      failed = true;
      console.error('[REFORGED AMMO] Disabled until reload after error: ' + error);
    }
  });
  console.info('[REFORGED AMMO] Loaded: 48-96 cartridges per ammo drop; Bandits 50%; explosive ammo unchanged.');
})();
