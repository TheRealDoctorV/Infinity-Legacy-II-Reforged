package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(targets="appeng.blockentity.misc.VibrationChamberBlockEntity",remap=false)
public abstract class VibrationAccelerationMixin {

 @Inject(method="getMaxEnergyRate",at=@At("RETURN"),cancellable=true)
 private void ilii$rate(CallbackInfoReturnable<Double> cir){cir.setReturnValue(cir.getReturnValue()*AccelerationCompat.multiplier(this));}

}
