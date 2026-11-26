package dk.ilii.earth.mixin;

import com.raiiiden.ragdollified.client.*;
import dk.ilii.earth.EarthMesh;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ClientRagdoll.class,remap=false)
public abstract class MeshBinding implements EarthMesh.Owner {
    @Unique private EarthMesh.Skin earth$skin;
    @Inject(method="<init>",at=@At("RETURN"))
    private void earth$bind(ClientRagdoll.SpawnData data,ClientPhysicsWorld world,CallbackInfo ci) {
        earth$skin=EarthMesh.bind((ClientRagdoll)(Object)this,data);
        if(Boolean.getBoolean("ilii.ragdoll.qa") && data.mobType!=null && data.mobType.startsWith("earthmobsmod:"))
            com.mojang.logging.LogUtils.getLogger().info("Earth mesh {} id {} bound {}",data.mobType,data.originalEntityId,earth$skin!=null);
    }
    @Override public EarthMesh.Skin earth$skin(){return earth$skin;}
}
