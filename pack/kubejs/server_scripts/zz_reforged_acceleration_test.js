// priority: -100000
// Temporary IL2: Reforged test overlay, explicitly requested by Nichlas.
// Runs after the original 4.8 rules. Remove this file and reload to restore
// upstream/mod-provided exclusions; normal costs and speed settings are retained.
ServerEvents.tags('block', function(event) {
  [
    'justdirethings:tick_speed_deny',
    'justdynathings:advanced_time_deny',
    'justdynathings:ticker_deny',
    'industrialforegoingsouls:cant_accelerate',
    'c:tick_acceleration_disallowed',
    'c:cant_tick_accelerate',
    'productivebees:untickable',
    'projecte:blacklist/time_watch'
  ].forEach(function(tag) { event.removeAll(tag); });
  console.info('[REFORGED ACCELERATION TEST] Cleared all eight block exclusion tags.');
});

ServerEvents.tags('block_entity_type', function(event) {
  event.removeAll('projecte:blacklist/time_watch');
});

ServerEvents.tags('entity_type', function(event) {
  event.removeAll('industrialforegoingsouls:cant_accelerate');
});
