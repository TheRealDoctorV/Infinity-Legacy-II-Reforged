// Retired factory items stay registered so existing inventories load.
ServerEvents.recipes(function(event) {
  event.remove({mod: 'shodscreatetacz'});
  event.remove({id: /^reforged:ammo_automation\//});
  event.remove({id: /^reforged:ammo_press\//});
});
