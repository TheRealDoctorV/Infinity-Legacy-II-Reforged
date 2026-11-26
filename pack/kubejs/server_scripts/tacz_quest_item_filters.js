// Match the TaCZ identity only, independent of loaded ammo, attachments or other gun state.
var iliiTaczCustomData = Java.loadClass('net.minecraft.core.component.DataComponents').CUSTOM_DATA;
FTBFilterSystemEvents.customFilter('iliitacz', function(event) {
 var parts=String(event.getData()).split('=');
 var stack=event.getStack();
 var key=parts[0];
 var expectedItem=key==='GunId'?'tacz:modern_kinetic_gun':key==='AmmoId'?'tacz:ammo':'';
 if(parts.length!==2||String(stack.id)!==expectedItem){event.cancel();return;}
 var data=stack.get(iliiTaczCustomData);
 if(data!==null&&String(data.copyTag().getString(key))===parts[1])event.success();
 else event.cancel();
});
