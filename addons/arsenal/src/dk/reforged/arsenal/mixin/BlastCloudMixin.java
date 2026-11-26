package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.fx.smoke.SmokeGrid;

@Mixin(targets="ua.zentix.incoming.client.far.FarBlasts$Event",remap=false)
public abstract class BlastCloudMixin implements BlastCloud {
    @Shadow @Final private double x;
    @Shadow @Final private double y;
    @Shadow @Final private double z;
    @Shadow @Final private long born;
    @Shadow private boolean alive;
    @Shadow private boolean soundPending;
    public Vec3 reforged$position(){return new Vec3(x,y,z);}
    public long reforged$born(){return born;}
    public boolean reforged$pendingSound(){return soundPending;}
    public void reforged$clear(){alive=false;}
    @ModifyVariable(method="emit",at=@At("HEAD"),argsOnly=true)
    private SmokeGrid.Sink reforged$fade(SmokeGrid.Sink out,double seconds,SmokeGrid.Sink original){
        // Cached samples stay raw. Their fade is applied at replay time, even on a busy frame.
        if(out instanceof RawSmokeSample)return out;
        return SmokeControl.fading(out,SmokeControl.opacity(((SmokeGrid.Source)(Object)this).age(seconds)*20));
    }
}
