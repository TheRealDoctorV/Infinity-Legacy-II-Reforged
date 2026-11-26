package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.*;
import com.mojang.blaze3d.vertex.*;
import com.raiiiden.ragdollified.*;
import com.raiiiden.ragdollified.client.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ClientRagdollRenderer.class,remap=false)
public abstract class GeoRenderMixin {
    @Shadow private static RagdollTransform limbOnly;
    @Inject(method="renderMobModel",at=@At("HEAD"),cancellable=true)
    private static void ilii$originalGeometry(ClientRagdoll rag, MobModelHelper.ModelType type,String id,ResourceLocation texture,
            PoseStack pose,MultiBufferSource buffers,VertexConsumer vc,int light,RagdollTransform torso,RagdollTransform head,
            RagdollTransform la,RagdollTransform ra,RagdollTransform ll,RagdollTransform rl,@Coerce Object scale,CallbackInfoReturnable<Object> cir) {
        GeoCorpseMesh mesh=((GeoMeshHolder)rag).ilii$geoMesh();
        if(mesh!=null) {mesh.render(pose,buffers,light,torso,new RagdollTransform[]{torso,head,ll,rl,la,ra},limbOnly);cir.setReturnValue(null);}
    }
}
