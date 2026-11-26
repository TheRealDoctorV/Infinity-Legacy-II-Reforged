// One-time live refresh for the already-running client; archived after verification.
// Persistent registration remains in reforged_hunting_jei.js.
(function () {
try {
  var huntingJeiRuntime = Java.loadClass('mezz.jei.common.Internal').getOptionalJeiRuntime()
  if (huntingJeiRuntime.isPresent()) {
    var huntingJeiTypes = Java.loadClass('mezz.jei.api.constants.VanillaTypes')
    var huntingJeiList = new (Java.loadClass('java.util.ArrayList'))()
    huntingJeiList.add(Item.of('hunting_dimension_reforged:hunting_portal'))
    huntingJeiRuntime.get().getIngredientManager().addIngredientsAtRuntime(huntingJeiTypes.ITEM_STACK, huntingJeiList)
    console.info('[Hunting JEI] Added Hunting Portal to the running JEI item list.')
  } else {
    console.info('[Hunting JEI] No running JEI session; persistent registration will add the portal.')
  }
} catch (error) {
  console.error('[Hunting JEI] Live refresh failed: ' + error)
}
})()
