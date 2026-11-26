package reforged.refit.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import net.minecraft.client.renderer.*;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import reforged.refit.PreviewFrame;

@Mixin(value=BedrockAttachmentModel.class,remap=false)
abstract class AttachmentModelMixin {
    @WrapMethod(method="render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFLnet/minecraft/client/renderer/MultiBufferSource;)V")
    private void measure(ItemStack part,ItemStack gun,PoseStack pose,ItemDisplayContext context,RenderType material,int light,int overlay,float alpha,MultiBufferSource buffers,Operation<Void> original){
        int previous=PreviewFrame.enterAttachment(part);
        try{original.call(part,gun,pose,context,material,light,overlay,alpha,buffers);}
        finally{PreviewFrame.leaveAttachment(previous);}
    }
}
