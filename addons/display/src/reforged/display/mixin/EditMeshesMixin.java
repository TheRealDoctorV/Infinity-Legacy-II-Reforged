package reforged.display.mixin;

import dev.kiyo.wallgun.*;
import dev.kiyo.wallgun.client.*;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import reforged.display.StandingPose;

@Mixin(value=EditMeshes.class,remap=false)
abstract class EditMeshesMixin {
    @Inject(method="render",at=@At("HEAD"))
    private static void ground(GunMeshes.Mesh mesh, int light, DisplayPose pose, BlockPos pos, RenderLevelStageEvent event, CallbackInfoReturnable<Boolean> ci) {
        ((StandingPose)(Object)pose).reforged$ground(mesh);
    }
}
