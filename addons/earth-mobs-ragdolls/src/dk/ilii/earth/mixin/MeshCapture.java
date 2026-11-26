package dk.ilii.earth.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dk.ilii.earth.EarthMesh;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value=LivingEntityRenderer.class,remap=false)
public abstract class MeshCapture {
    @WrapMethod(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void earth$record(LivingEntity entity,float yaw,float partial,PoseStack ps,MultiBufferSource buffers,int light,Operation<Void> original) {
        var take=EarthMesh.start(entity,ps);
        if(take==null) {original.call(entity,yaw,partial,ps,buffers,light);return;}
        boolean completed=false;
        try {original.call(entity,yaw,partial,ps,take.mirror(buffers),light);completed=true;}
        finally {take.finish(completed);}
    }
}
