package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.client.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.client.fx.plume.Motor;
import ua.zentix.incoming.client.fx.smoke.*;

@Mixin(value=LaunchCloud.class,remap=false)
public abstract class NuclearLaunchCloudMixin implements LaunchSmoke {
    @Shadow @Final private double born;
    @Shadow @Final private double groundY;
    @Shadow private double heat, sumX, sumZ;
    @Unique private boolean reforged$nuclear;

    @Inject(method="feed(Lua/zentix/incoming/client/fx/plume/Motor;DDDDDDDD)Z",at=@At("HEAD"))
    private void reforged$identify(Motor motor,double dt,double seconds,double x,double y,double z,
            double jx,double jy,double jz,CallbackInfoReturnable<Boolean> cir) {
        if(NuclearLaunchSmoke.motor(motor))reforged$nuclear=true;
    }
    public double reforged$launchOpacity(double seconds) {
        if(!reforged$nuclear)return 1;
        if(heat>0&&SmokeControl.suppressed(sumX/heat,groundY,sumZ/heat))return 0;
        return NuclearLaunchSmoke.fade(Math.max(0,seconds-born),NuclearLaunchSmoke.cloudSeconds());
    }
    @Inject(method="ended",at=@At("HEAD"),cancellable=true)
    private void reforged$expire(CallbackInfoReturnable<Boolean> cir) {
        if(reforged$nuclear&&reforged$launchOpacity(SmokeGrid.seconds(0))<=0)cir.setReturnValue(true);
    }
    @Inject(method="emit",at=@At("HEAD"),cancellable=true)
    private void reforged$stop(double seconds,SmokeGrid.Sink sink,CallbackInfoReturnable<Boolean> cir) {
        if(reforged$nuclear&&reforged$launchOpacity(seconds)<=0)cir.setReturnValue(false);
    }
    @ModifyVariable(method="emit",at=@At("HEAD"),argsOnly=true)
    private SmokeGrid.Sink reforged$fade(SmokeGrid.Sink sink,double seconds,SmokeGrid.Sink original) {
        // Cache raw masses; fade at replay time so a busy frame cannot retain a dark old snapshot.
        return sink instanceof RawSmokeSample?sink:SmokeControl.fading(sink,reforged$launchOpacity(seconds));
    }
}
