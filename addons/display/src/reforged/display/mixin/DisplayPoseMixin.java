package reforged.display.mixin;

import dev.kiyo.wallgun.DisplayPose;
import dev.kiyo.wallgun.client.GunMeshes;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import reforged.display.*;

@Mixin(value=DisplayPose.class,remap=false)
abstract class DisplayPoseMixin implements StandingPose {
    @Shadow @Final private Direction facing;
    @Shadow @Final private boolean flipped;
    @Shadow @Final private float cos, sin, depthSum;
    @Unique private boolean reforged$standing;
    @Unique private float reforged$bottom;

    public void reforged$ground(GunMeshes.Mesh mesh) {
        if (facing == Direction.UP && flipped) {
            reforged$bottom = ((MeshBounds)(Object)mesh).reforged$minY();
            reforged$standing = true;
        }
    }
    @Inject(method="point(FFFLorg/joml/Vector3f;)Lorg/joml/Vector3f;",at=@At("HEAD"),cancellable=true)
    private void point(float x, float y, float z, Vector3f out, CallbackInfoReturnable<Vector3f> ci) {
        if (!reforged$standing) return;
        x -= .5f;
        z -= depthSum * .5f;
        ci.setReturnValue(out.set(.5f + cos*x - sin*z, y - reforged$bottom, .5f + sin*x + cos*z));
    }
    @Inject(method="normal(FFFLorg/joml/Vector3f;)Lorg/joml/Vector3f;",at=@At("HEAD"),cancellable=true)
    private void normal(float x, float y, float z, Vector3f out, CallbackInfoReturnable<Vector3f> ci) {
        if (reforged$standing) ci.setReturnValue(out.set(cos*x - sin*z, y, sin*x + cos*z));
    }
}
