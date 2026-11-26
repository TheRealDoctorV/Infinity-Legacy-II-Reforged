package reforged.refit.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import net.minecraft.client.renderer.*;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import reforged.refit.PreviewFrame;
@Mixin(value=GunItemRendererWrapper.class,remap=false)
abstract class RefitRenderMixin {
    @WrapOperation(method="lambda$renderFirstPerson$5",at=@At(value="INVOKE",target="Lcom/tacz/guns/client/model/BedrockGunModel;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private void fit(BedrockGunModel model,PoseStack pose,ItemStack stack,ItemDisplayContext context,RenderType material,int light,int overlay,MultiBufferSource buffers,Operation<Void> original){
        boolean active=PreviewFrame.begin(pose,stack);
        try{original.call(model,pose,stack,context,material,light,overlay,buffers);}
        finally{if(active)PreviewFrame.end(pose);}
    }
}
