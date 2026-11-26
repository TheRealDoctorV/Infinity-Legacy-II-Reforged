package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.nuclear.*;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.net.S2C;
@Mixin(value=NukeDust.class,remap=false)
public abstract class NuclearDustMixin {
    @Inject(method="front",at=@At("HEAD"),cancellable=true)
    private static void reforged$front(ClientNuclear.Active a,Vec3 eye,CallbackInfo ci){
        if(NuclearSmokeControl.hidden(a.d))ci.cancel();
    }
    @Inject(method="debris",at=@At("HEAD"),cancellable=true)
    private static void reforged$debris(ClientNuclear.Active a,S2C.NukeDebris p,CallbackInfo ci){
        if(NuclearSmokeControl.hidden(a.d))ci.cancel();
    }
}
