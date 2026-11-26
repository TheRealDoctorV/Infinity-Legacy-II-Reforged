package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.CaliberAmputation;
import com.raiiiden.ragdollified.RagdollPart;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.raiiiden.ragdollifiedamp.LimbLaunch",remap=false)
public abstract class CaliberLimbLaunchMixin {
 @Inject(method="boundedPush",at=@At("RETURN"),cancellable=true)
 private static void ilii$push(RandomSource random,RagdollPart part,Vec3 outward,Vec3 direction,CallbackInfoReturnable<Vec3> cir){
  cir.setReturnValue(CaliberAmputation.launch(cir.getReturnValue(),part,direction));
 }
}
