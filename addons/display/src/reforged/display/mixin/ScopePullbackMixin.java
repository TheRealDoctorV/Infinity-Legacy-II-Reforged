package reforged.display.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import reforged.display.ScopeFraming;

@Pseudo
@Mixin(targets = "com.raiiiden.taczso.PipScopeRenderer", remap = false)
abstract class ScopePullbackMixin {
    // With the authored model FOV, a second movement towards the eye would oversize the lens.
    @Inject(method = "gunPullback", at = @At("HEAD"), cancellable = true)
    private static void keepPackEyePosition(float aim, CallbackInfoReturnable<Float> result) {
        if (ScopeFraming.usesPackFraming()) result.setReturnValue(0.0f);
    }
}
