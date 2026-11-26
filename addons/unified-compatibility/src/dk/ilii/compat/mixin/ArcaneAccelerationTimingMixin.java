package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.beiwu.thaumicenergistics_ce.blockentity.assembler.BlockEntityArcaneAssembler;
@Pseudo
@Mixin(targets="com.beiwu.thaumicenergistics_ce.blockentity.assembler.AssemblerUpgrades",remap=false)
public abstract class ArcaneAccelerationTimingMixin {

 @Shadow @Final private BlockEntityArcaneAssembler owner;
 @Inject(method="ticksPerCraft",at=@At("RETURN"),cancellable=true)
 private void ilii$time(CallbackInfoReturnable<Integer> cir){cir.setReturnValue(AccelerationCompat.shorten(cir.getReturnValue(),AccelerationCompat.containerMultiplier(owner.getInventory())));}

}
