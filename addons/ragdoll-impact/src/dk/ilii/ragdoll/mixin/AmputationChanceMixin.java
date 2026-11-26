package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.CaliberAmputation;
import com.raiiiden.ragdollified.RagdollPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.raiiiden.ragdollifiedamp.AmputationRoll",remap=false)
public abstract class AmputationChanceMixin {
 @Inject(method="aliveChance",at=@At("HEAD"),cancellable=true)
 private static void ilii$alive(RagdollPart part,float damage,boolean sharp,double armor,CallbackInfoReturnable<Double> cir){
  if(CaliberAmputation.current()!=null)cir.setReturnValue(CaliberAmputation.chance(part,armor,true));
 }
 @Inject(method="deathChance",at=@At("HEAD"),cancellable=true)
 private static void ilii$death(RagdollPart part,float damage,float overkill,boolean sharp,double armor,CallbackInfoReturnable<Double> cir){
  if(CaliberAmputation.current()!=null)cir.setReturnValue(CaliberAmputation.chance(part,armor,false));
 }
 @Inject(method="deadChance",at=@At("HEAD"),cancellable=true)
 private static void ilii$dead(RagdollPart part,double impulse,double armor,CallbackInfoReturnable<Double> cir){
  if(CaliberAmputation.current()!=null)cir.setReturnValue(CaliberAmputation.corpseChance(part,armor));
 }
}
