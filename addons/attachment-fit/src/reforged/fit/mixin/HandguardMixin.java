package reforged.fit.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value=BedrockAttachmentModel.class,remap=false)
abstract class HandguardMixin {
    @Unique private static final ResourceLocation REFORGED_OTS = ResourceLocation.parse("ccrp:ots_14_2a");

    @Unique private static boolean reforged$present(ResourceLocation id) {
        return id!=null && !id.getPath().equals("empty");
    }
    @Unique private static boolean reforged$equipped(IGun gun, ItemStack stack, AttachmentType type) {
        return reforged$present(gun.getAttachmentId(stack,type)) || reforged$present(gun.getBuiltInAttachmentId(stack,type));
    }
    @WrapMethod(method="render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFLnet/minecraft/client/renderer/MultiBufferSource;)V")
    private void renderAtVisibleEnd(ItemStack part, ItemStack stack, PoseStack pose, ItemDisplayContext context, RenderType material,
                                    int light, int overlay, float alpha, MultiBufferSource buffers, Operation<Void> original) {
        var attachment=IAttachment.getIAttachmentOrNull(part);
        var gun=IGun.getIGunOrNull(stack);
        boolean extended=gun!=null && attachment!=null && attachment.getType(part)==AttachmentType.MUZZLE
                && REFORGED_OTS.equals(gun.getGunId(stack))
                && (reforged$equipped(gun,stack,AttachmentType.GRIP) || reforged$equipped(gun,stack,AttachmentType.LASER));
        if(!extended){
            original.call(part,stack,pose,context,material,light,overlay,alpha,buffers);
            return;
        }
        // This pack draws an extra 5.3625 mesh units of handguard only in this configuration.
        pose.pushPose();
        try {
            pose.translate(0,0,-5.3625/16);
            original.call(part,stack,pose,context,material,light,overlay,alpha,buffers);
        } finally {pose.popPose();}
    }
}
