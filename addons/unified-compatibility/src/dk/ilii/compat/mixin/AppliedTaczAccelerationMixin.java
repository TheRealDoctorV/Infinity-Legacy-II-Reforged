package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="me.myogoo.appliedtacz.block.blcokentity.AEMolecularAssemblerBlockEntity",remap=false)
public abstract class AppliedTaczAccelerationMixin {

 @Inject(method="getCraftTicks",at=@At("RETURN"),cancellable=true)
 private void ilii$time(CallbackInfoReturnable<Integer> cir){cir.setReturnValue(AccelerationCompat.shorten(cir.getReturnValue(),AccelerationCompat.multiplier(this)));}

}
