package reforged.display.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.client.event.CameraSetupEvent;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import reforged.display.ScopeFraming;

@Mixin(value = CameraSetupEvent.class, remap = false)
abstract class ScopeModelFovMixin {
    // Use the pack's normal interpolation for the hand projection. World FOV and lens sampling
    // are separate passes and must still be owned by the PiP renderer.
    @WrapOperation(method = "applyGunModelFovModifying", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
    private static float packModelFov(float progress, float start, float end, Operation<Float> original) {
        return ScopeFraming.usesPackFraming() ? Mth.lerp(progress, start, end) : original.call(progress, start, end);
    }
}
