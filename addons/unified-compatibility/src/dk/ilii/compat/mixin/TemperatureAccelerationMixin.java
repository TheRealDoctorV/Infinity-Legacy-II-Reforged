package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.wintercogs.appliedpneumatics.common.blocks.entitis.METemperatureInterfaceBlockEntity",remap=false)
public abstract class TemperatureAccelerationMixin {

 @Shadow private int maxTemperatureChangePerTick;
 @Inject(method="onUpgradesChanged",at=@At("TAIL"))
 private void ilii$speed(CallbackInfo ci){maxTemperatureChangePerTick=AccelerationCompat.scale(maxTemperatureChangePerTick,this);}

}
