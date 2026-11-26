package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.nuclear.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
@Mixin(value=NukeWater.class,remap=false)
public abstract class NuclearWaterMixin {
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private static void reforged$water(ClientNuclear.Active a,ClientLevel level,Vec3 eye,CallbackInfo ci){
        if(NuclearSmokeControl.hidden(a.d))ci.cancel();
    }
}
