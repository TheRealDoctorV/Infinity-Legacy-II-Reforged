package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.raishxn.ufo.block.entity.DimensionalMatterAssemblerBlockEntity",remap=false)
public abstract class UfoAccelerationMixin {

 @ModifyVariable(method="lambda$tickingRequest$13",at=@At("STORE"),name="baseSpeedFactor")
 private int ilii$speed(int speed){return AccelerationCompat.scale(speed,this);}

}
