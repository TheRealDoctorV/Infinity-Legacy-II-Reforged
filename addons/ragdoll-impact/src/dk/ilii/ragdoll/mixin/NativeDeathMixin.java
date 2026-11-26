package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.CompatibilityPolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.raiiiden.ragdollified.config.RagdollifiedConfig", remap=false)
public abstract class NativeDeathMixin {
    @Inject(method="isRagdollEnabledFor", at=@At("HEAD"), cancellable=true)
    private static void ilii$preserveNativeDeath(String id, boolean player, String dimension, CallbackInfoReturnable<Boolean> cir) {
        if (!player && CompatibilityPolicy.NATIVE_DEATH.contains(id)) cir.setReturnValue(false);
    }
}
