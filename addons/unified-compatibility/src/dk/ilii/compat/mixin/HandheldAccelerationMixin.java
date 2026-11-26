package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.core.definitions.AEItems;
import net.minecraft.world.level.ItemLike;

@Mixin(targets="appeng.api.upgrades.UpgradeInventory",remap=false)
public abstract class HandheldAccelerationMixin {

 @Inject(method="getInstalledUpgrades",at=@At("RETURN"),cancellable=true)
 private void ilii$recognize(ItemLike card,CallbackInfoReturnable<Integer> cir){
  if(card.asItem()==AEItems.SPEED_CARD.asItem())cir.setReturnValue(AccelerationCompat.handheldCount((IUpgradeInventory)this,cir.getReturnValue()));
 }

}
