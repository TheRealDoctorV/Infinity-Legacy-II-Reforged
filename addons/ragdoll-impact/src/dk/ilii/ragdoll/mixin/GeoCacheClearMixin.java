package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.GeoCorpseMesh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.raiiiden.ragdollified.client.ClientRagdollManager",remap=false)
public abstract class GeoCacheClearMixin {
    @Inject(method="clear",at=@At("HEAD"))
    private static void ilii$releaseMeshes(CallbackInfo ci){GeoCorpseMesh.clear();}
}
