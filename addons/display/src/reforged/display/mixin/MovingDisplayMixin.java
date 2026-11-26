package reforged.display.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.kiyo.wallgun.*;
import dev.kiyo.wallgun.client.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import reforged.display.StandingPose;

@Mixin(value=CreateMovingGuns.class,remap=false)
abstract class MovingDisplayMixin {
    @ModifyExpressionValue(method="build",at=@At(value="NEW",target="dev/kiyo/wallgun/DisplayPose"))
    private static DisplayPose ground(DisplayPose pose, @Local(argsOnly=true) GunMeshes.Mesh mesh) {
        ((StandingPose)(Object)pose).reforged$ground(mesh);
        return pose;
    }
}
