package reforged.hand.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.client.model.ExternalGunModel;
import com.tacz.guns.client.renderer.external.ExternalGunEffects;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import reforged.hand.PlayerSupportPose;

@Mixin(value=ExternalGunEffects.class,remap=false)
abstract class ExternalGripMixin {
    // TaCZ supplies the final per-attachment transform here even for cached GPU meshes.
    @Inject(method="renderLasers",at=@At("HEAD"))
    private static void sample(ExternalGunModel model,ItemStack attachment,PoseStack pose,MultiBufferSource buffers,CallbackInfo ci){
        var state=PlayerSupportPose.drawing;
        if(state!=null && attachment.getItem() instanceof IAttachment item){
            pose.pushPose();
            try{pose.scale(-1,-1,1);state.mount(pose,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,item.getAttachmentId(attachment));}
            finally{pose.popPose();}
        }
    }
}
