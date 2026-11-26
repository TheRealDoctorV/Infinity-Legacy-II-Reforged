package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import dk.reforged.arsenal.ArsenalConfig;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.client.nuclear.ClientNuclear;

@Mixin(targets="ua.zentix.incoming.client.nuclear.NukeDust",remap=false)
public abstract class NuclearDustFadeMixin {
    @Shadow private static float veil,veilTarget;
    @Inject(method="tick",at=@At("RETURN"))
    private static void reforged$veil(CallbackInfo ci) {
        double maximum=0;
        for(var a:ClientNuclear.detonations())maximum=Math.max(maximum,NuclearSmokeFade.opacity(a,0));
        // Keep native easing, but prevent its cached screen veil outliving all source clouds.
        veil=Math.min(veil,(float)maximum);veilTarget=Math.min(veilTarget,(float)maximum);
    }
    @ModifyArg(method={"front","gust"},at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/particle/Fx$Spec;life(I)Lua/zentix/incoming/client/fx/particle/Fx$Spec;"),index=0)
    private static int reforged$life(int original,@Local(argsOnly=true) ClientNuclear.Active a) {
        return Math.max(1,Math.min(original,(int)Math.ceil(ArsenalConfig.nuclearSmokeTicks()-a.ticks(0))));
    }
    @ModifyArg(method={"front","gust"},at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/particle/Fx$Spec;alpha(F)Lua/zentix/incoming/client/fx/particle/Fx$Spec;"),index=0)
    private static float reforged$alpha(float original,@Local(argsOnly=true) ClientNuclear.Active a) {
        return original*(float)NuclearSmokeFade.opacity(a,0);
    }
    @Inject(method="front",at=@At("HEAD"),cancellable=true)
    private static void reforged$front(ClientNuclear.Active a,Vec3 eye,CallbackInfo ci) {
        if(NuclearSmokeFade.opacity(a,0)<=0)ci.cancel();
    }
    @Inject(method="gust",at=@At("HEAD"),cancellable=true)
    private static void reforged$gust(ClientNuclear.Active a,Vec3 eye,double psi,int age,CallbackInfo ci) {
        if(NuclearSmokeFade.opacity(a,0)<=0)ci.cancel();
    }
}
