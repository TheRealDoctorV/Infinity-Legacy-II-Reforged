package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.client.fx.smoke.SmokeGrid;

@Mixin(targets="ua.zentix.incoming.client.nuclear.BlastDust",remap=false)
public abstract class NuclearDebrisFadeMixin {
    @Shadow @Final private ClientNuclear.Active a;
    @Shadow abstract void end();
    @ModifyVariable(method="emit",at=@At("HEAD"),argsOnly=true)
    private SmokeGrid.Sink reforged$dust(SmokeGrid.Sink out) {return SmokeControl.fading(out,NuclearSmokeFade.opacity(a,0));}
    @Inject(method="emit",at=@At("HEAD"),cancellable=true)
    private void reforged$expired(double seconds,SmokeGrid.Sink out,CallbackInfoReturnable<Boolean> cir) {
        if(NuclearSmokeFade.opacity(a,0)<=0){end();cir.setReturnValue(false);}
    }
}
