package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.wintercogs.appliedpneumatics.common.blocks.entitis.MEAmadronProcessStationBlockEntity",remap=false)
public abstract class AmadronAccelerationMixin {

 @ModifyVariable(method="doJob",at=@At("HEAD"),ordinal=1,argsOnly=true)
 private int ilii$batch(int units){return AccelerationCompat.multiplier(this)<=1?units:Math.min(4096,AccelerationCompat.scale(units,this));}

}
