package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.SmokeControl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="ua.zentix.incoming.client.fx.Fragments$Fragment",remap=false)
public abstract class SmokeFragmentMixin extends Particle {
    protected SmokeFragmentMixin(ClientLevel level,double x,double y,double z){super(level,x,y,z);}
    @Inject(method={"tick","render"},at=@At("HEAD"),cancellable=true)
    private void reforged$clear(CallbackInfo ci){
        if(SmokeControl.suppressed(x,y,z)){remove();ci.cancel();}
    }
}
