package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.ArsenalConfig;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.nuclear.ClientNuclear;

@Mixin(targets="ua.zentix.incoming.client.nuclear.NukeAsh",remap=false)
public abstract class NuclearAshFadeMixin {
    @ModifyArg(method="tick",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/particle/Fx$Spec;life(I)Lua/zentix/incoming/client/fx/particle/Fx$Spec;"),index=0)
    private static int reforged$lifetime(int original,@Local(argsOnly=true) ClientNuclear.Active a) {
        return a==null?original:Math.max(1,Math.min(original,(int)Math.ceil(ArsenalConfig.nuclearSmokeTicks()-a.ticks(0))));
    }
}
