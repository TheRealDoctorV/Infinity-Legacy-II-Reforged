package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearLaunchSmoke;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.fx.plume.TrailModel;
import ua.zentix.incoming.util.Air;
@Mixin(value=TrailModel.class,remap=false)
public abstract class NuclearTrailFadeMixin {
    @Inject(method="birth",at=@At("RETURN"))
    private static void reforged$life(TrailModel.Trail trail,double inv,double y,double wind,Air air,double[] out,CallbackInfo ci) {
        if(NuclearLaunchSmoke.motor(trail.motor())) {out[0]=Math.min(out[0],NuclearLaunchSmoke.trailSeconds());out[1]=Math.min(out[1],NuclearLaunchSmoke.trailSeconds());}
    }
    @ModifyVariable(method="look(Lua/zentix/incoming/client/fx/plume/TrailModel$Trail;DDDDDDDDD[D)V",at=@At("HEAD"),argsOnly=true,ordinal=8)
    private static double reforged$mass(double mass,TrailModel.Trail trail,double age,double inv,double ice,double wind,
            double excess,double rise,double brunt,double stability,double original,double[] out) {
        return NuclearLaunchSmoke.motor(trail.motor())?mass*NuclearLaunchSmoke.fade(age,NuclearLaunchSmoke.trailSeconds()):mass;
    }
}
