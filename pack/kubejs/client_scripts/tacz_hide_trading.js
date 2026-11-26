// Hide only the removed trading station and its matching assembler variants. Other stations stay visible.
RecipeViewerEvents.removeEntries('item', function(event) {
 var dataType=Java.loadClass('net.minecraft.core.component.DataComponents').CUSTOM_DATA;
 event.remove(function(stack) {
  var id=String(stack.id);
  if(id.indexOf('tacz:')!==0 && id.indexOf('appliedtacz:')!==0)return false;
  var data=stack.get(dataType);if(data===null)return false;
  return String(data.copyTag().getString('BlockId'))==='zugzwang:vendor_sculpture_cimasilchin';
 });
});
