package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.ArsenalConfig;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.client.nuclear.ClientNuclear;

@Mixin(targets="ua.zentix.incoming.client.nuclear.NukeWater",remap=false)
public abstract class NuclearWaterFadeMixin {
    @Inject(method="front",at=@At("HEAD"),cancellable=true)
    private static void reforged$front(ClientNuclear.Active a,ClientLevel level,Vec3 eye,CallbackInfo ci) {
        if(NuclearSmokeFade.opacity(a,0)<=0)ci.cancel();
    }
    @ModifyArg(method="front",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/particle/Fx$Spec;life(I)Lua/zentix/incoming/client/fx/particle/Fx$Spec;"),index=0)
    private static int reforged$life(int original,@Local(argsOnly=true) ClientNuclear.Active a) {
        return Math.max(1,Math.min(original,(int)Math.ceil(ArsenalConfig.nuclearSmokeTicks()-a.ticks(0))));
    }
    @ModifyArg(method="front",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/particle/Fx$Spec;alpha(F)Lua/zentix/incoming/client/fx/particle/Fx$Spec;"),index=0)
    private static float reforged$alpha(float original,@Local(argsOnly=true) ClientNuclear.Active a) {
        return original*(float)NuclearSmokeFade.opacity(a,0);
    }
}
