package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.client.fx.smoke.*;
import ua.zentix.incoming.nuclear.Detonation;

@Mixin(value=Puffs.class,remap=false)
public abstract class NuclearPuffsFadeMixin implements NuclearPuff {
    @Shadow public abstract void end();
    @Unique private Detonation reforged$event;
    @Unique private double reforged$born;
    public void reforged$nuclear(Detonation event,int ticks) {
        reforged$event=event;reforged$born=SmokeGrid.seconds(0)-ticks/20.0;
    }
    @Unique private double reforged$fade() {
        return reforged$event==null?1:NuclearSmokeControl.hidden(reforged$event)?0:
            NuclearSmokeFade.opacity((SmokeGrid.seconds(0)-reforged$born)*20);
    }
    @ModifyVariable(method="emit",at=@At("HEAD"),argsOnly=true)
    private SmokeGrid.Sink reforged$smoke(SmokeGrid.Sink out) {
        return reforged$event==null?out:SmokeControl.fading(out,reforged$fade());
    }
    @Inject(method="emit",at=@At("HEAD"),cancellable=true)
    private void reforged$expired(double seconds,SmokeGrid.Sink out,CallbackInfoReturnable<Boolean> cir) {
        if(reforged$event!=null&&reforged$fade()<=0){end();cir.setReturnValue(false);}
    }
}
