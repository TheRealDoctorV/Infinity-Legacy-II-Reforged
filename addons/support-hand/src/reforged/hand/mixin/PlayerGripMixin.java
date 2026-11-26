package reforged.hand.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.model.functional.AttachmentRender;
import com.tacz.guns.client.model.IFunctionalRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.*;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import reforged.hand.PlayerSupportPose;

@Mixin(value=AttachmentRender.class,remap=false)
abstract class PlayerGripMixin {
    @Inject(method="renderAttachment(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/attachment/AttachmentType;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Consumer;)V",at=@At("HEAD"))
    private static void sample(ItemStack attachment, ItemStack gun,AttachmentType type,PoseStack pose,ItemDisplayContext ctx,int light,int overlay,MultiBufferSource buffers,Consumer<IFunctionalRenderer> deferred,CallbackInfo ci){
        var state=PlayerSupportPose.drawing;
        if(state!=null && type==AttachmentType.GRIP && attachment.getItem() instanceof IAttachment item)state.mount(pose,ctx,item.getAttachmentId(attachment));
    }
}
