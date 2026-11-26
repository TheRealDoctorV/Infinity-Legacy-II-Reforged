package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeControl;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.multiplayer.ClientLevel;
import ua.zentix.incoming.client.fx.smoke.Puffs;
import ua.zentix.incoming.nuclear.Detonation;
@Mixin(targets="ua.zentix.incoming.client.nuclear.FlashAftermath$Smoke",remap=false)
public abstract class NuclearScorchSmokeMixin {
    @Shadow @Final private Detonation d;
    @Shadow private Puffs smoke;
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private void reforged$stop(ClientLevel level,int t,CallbackInfoReturnable<Boolean> cir){
        if(NuclearSmokeControl.hidden(d)){
            if(smoke!=null)smoke.end();
            cir.setReturnValue(false);
        }
    }
}
