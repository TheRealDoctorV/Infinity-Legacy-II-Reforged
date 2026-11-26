package dk.ilii.earth.mixin;

import dk.ilii.earth.EarthMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.ragdollified.client.*;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ClientRagdollRenderer.class,remap=false)
public abstract class MeshRender {
    @Inject(method="renderMobRagdoll",at=@At("HEAD"),cancellable=true)
    private static void earth$render(ClientRagdoll rag,ClientRagdoll.TransformSnapshot snapshot,PoseStack pose,MultiBufferSource buffers,int light,float partial,double distance,CallbackInfo ci) {
        var skin=((EarthMesh.Owner)rag).earth$skin();
        if(skin!=null && skin.render(rag,pose,buffers,light)) ci.cancel();
    }
}
