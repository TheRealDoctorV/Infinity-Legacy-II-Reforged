package dk.reforged.arsenal.mixin;
import java.util.List;
import dk.reforged.arsenal.client.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.net.S2C;

@Mixin(value=ClientNuclear.class,remap=false)
public abstract class NuclearVisualFilterMixin {
    @Inject(method="detonations",at=@At("RETURN"),cancellable=true)
    private static void reforged$visible(CallbackInfoReturnable<List<ClientNuclear.Active>> cir){
        var all=cir.getReturnValue();
        if(all.stream().anyMatch(a->NuclearSmokeControl.hidden(a.d)))
            cir.setReturnValue(all.stream().filter(a->!NuclearSmokeControl.hidden(a.d)).toList());
    }
    @Inject(method="sync",at=@At("RETURN"))
    private static void reforged$resync(CallbackInfo ci){SmokeControl.pruneNuclear();}
    @Inject(method="detonation",at=@At("RETURN"))
    private static void reforged$packet(S2C.NukeDetonation p,boolean live,CallbackInfo ci){
        SmokeControl.pruneNuclear();
        // A repeated live packet after a sync must not restore the cached flash.
        if(live&&NuclearSmokeControl.hidden(p.detonation()))NuclearSmokeControl.resetView();
    }
}
