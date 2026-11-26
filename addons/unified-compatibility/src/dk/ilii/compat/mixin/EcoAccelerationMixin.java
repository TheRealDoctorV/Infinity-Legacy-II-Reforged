package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="cn.dancingsnow.neoecoae.blocks.entity.ECOIntegratedWorkingStationBlockEntity",remap=false)
public abstract class EcoAccelerationMixin {

 @Shadow public abstract int getMaxProcessingTime();
 @ModifyVariable(method="lambda$tickingRequest$1",at=@At("STORE"),name="speedFactor")
 private int ilii$speed(int speed){return AccelerationCompat.multiplier(this)<=1?speed:Math.min(Math.max(1,getMaxProcessingTime()),AccelerationCompat.scale(speed,this));}

}
