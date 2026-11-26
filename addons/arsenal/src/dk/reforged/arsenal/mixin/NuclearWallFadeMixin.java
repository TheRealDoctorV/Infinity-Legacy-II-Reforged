package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.nuclear.Detonation;

@Mixin(targets="ua.zentix.incoming.client.nuclear.BlastWall",remap=false)
public abstract class NuclearWallFadeMixin {
    @Shadow @Final private Detonation d;
    @Inject(method="slot",at=@At("RETURN"))
    private void reforged$wall(double seconds,float[] out,CallbackInfoReturnable<Boolean> cir) {
        float f=(float)NuclearSmokeFade.opacity(seconds*20*d.scale());
        out[3]*=f;out[7]*=f;out[18]*=f;
    }
}
