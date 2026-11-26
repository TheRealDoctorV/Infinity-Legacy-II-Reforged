package reforged.fit.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import reforged.fit.ModelPlacement;

@Mixin(value=BedrockGunModel.class,remap=false)
abstract class GunPoseMixin {
    @WrapMethod(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V")
    private void positionParts(PoseStack pose, ItemStack gun, ItemDisplayContext context, RenderType material,
            int light, int overlay, float red,float green,float blue,float alpha,MultiBufferSource buffers,Operation<Void> render) {
        var moves=ModelPlacement.forStack(gun);
        if(moves.isEmpty()) {
            render.call(pose,gun,context,material,light,overlay,red,green,blue,alpha,buffers);
            return;
        }
        try(var positions=new ModelPlacement((BedrockGunModel)(Object)this)) {
            for(var move:moves) positions.apply(move,pose,buffers,light,overlay,alpha);
            render.call(pose,gun,context,material,light,overlay,red,green,blue,alpha,buffers);
        }
    }
}
