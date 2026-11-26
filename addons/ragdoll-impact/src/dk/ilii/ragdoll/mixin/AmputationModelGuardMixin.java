package dk.ilii.ragdoll.mixin;
import com.raiiiden.ragdollified.RagdollPart;
import dk.ilii.ragdoll.CompatibilityPolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.raiiiden.ragdollified.network.RagdollSpawnPacket",remap=false)
public abstract class AmputationModelGuardMixin {
 @Shadow @Final private String mobType;
 @Shadow @Final private boolean isPlayer;
 @Inject(method="canLosePart",at=@At("HEAD"),cancellable=true)
 private void ilii$matchingLimbModel(RagdollPart part,CallbackInfoReturnable<Boolean> cir){
  if(!isPlayer && (CompatibilityPolicy.NATIVE_DEATH.contains(mobType)||mobType.equals("allthemodium:piglich"))) cir.setReturnValue(false);
 }
}
