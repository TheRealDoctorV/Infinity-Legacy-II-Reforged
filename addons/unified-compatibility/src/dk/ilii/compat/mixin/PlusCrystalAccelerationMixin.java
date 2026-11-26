package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.extendedae_plus.content.crystal.SuperCrystalAssemblerBlockEntity",remap=false)
public abstract class PlusCrystalAccelerationMixin {

 @ModifyVariable(method="tickingRequest",at=@At("STORE"),name="speed")
 private int ilii$speed(int speed){return AccelerationCompat.multiplier(this)<=1?speed:Math.min(200,AccelerationCompat.scale(speed,this));}

}
