package dk.reforged.taczfix.mixin;

import com.tacz.guns.util.math.MathUtil;
import dk.reforged.taczfix.StableEulerAngles;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MathUtil.class, remap = false)
public abstract class RefitMathMixin {
    @Inject(method = "getEulerAngles(Lorg/joml/Matrix4f;)Lorg/joml/Vector3f;",
        at = @At("HEAD"), cancellable = true, require = 1)
    private static void reforged$keepRefitRotationFinite(Matrix4f matrix,
            CallbackInfoReturnable<Vector3f> callback) {
        if (StableEulerAngles.needsClamp(matrix)) {
            callback.setReturnValue(StableEulerAngles.extract(matrix));
        }
    }
}
