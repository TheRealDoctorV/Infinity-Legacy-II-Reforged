package reforged.fit.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import reforged.fit.ShieldFit;

@Mixin(value=BedrockAttachmentModel.class,remap=false)
abstract class ShieldModelMixin {
    @Unique private ShieldFit reforged$panel;
    @Unique private boolean reforged$panelChecked;
    @WrapMethod(method="render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFLnet/minecraft/client/renderer/MultiBufferSource;)V")
    private void choosePanel(ItemStack part, ItemStack gun, PoseStack pose, ItemDisplayContext context,
                             RenderType material,int light,int overlay,float alpha,MultiBufferSource buffers,
                             Operation<Void> original) {
        if (ShieldFit.applies(part,gun)) {
            if (!reforged$panelChecked) {
                reforged$panel=ShieldFit.create((BedrockAttachmentModel)(Object)this);
                reforged$panelChecked=true;
            }
            if (reforged$panel!=null) {
                reforged$panel.render(()->original.call(part,gun,pose,context,material,light,overlay,alpha,buffers));
                return;
            }
        }
        original.call(part,gun,pose,context,material,light,overlay,alpha,buffers);
    }
}
