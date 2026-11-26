package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.*;
import com.raiiiden.ragdollified.client.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ClientRagdoll.class,remap=false)
public abstract class GeoCaptureMixin implements GeoMeshHolder {
    @Unique private GeoCorpseMesh ilii$mesh;
    public GeoCorpseMesh ilii$geoMesh(){return ilii$mesh;}
    @Inject(method="<init>",at=@At("RETURN"))
    private void ilii$capture(ClientRagdoll.SpawnData data,ClientPhysicsWorld world,CallbackInfo ci) {
        if(world!=null) ilii$mesh=GeoCorpseMesh.capture(data,((ClientRagdoll)(Object)this).ragdollParts);
    }
}
