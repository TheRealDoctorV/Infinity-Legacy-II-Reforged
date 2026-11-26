package reforged.hand.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import com.tacz.guns.client.resource.GunDisplayInstance;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import reforged.hand.PlayerSupportPose;

@Mixin(value = GunItemRendererWrapper.class, remap = false)
abstract class PlayerGripDetailMixin {
    @ModifyExpressionValue(method = "lambda$renderByItem$6", at = @At(value = "INVOKE",
            target = "Lcom/tacz/guns/util/RenderDistance;inRenderHighPolyModelDistance(Lcom/mojang/blaze3d/vertex/PoseStack;)Z"))
    private static boolean useVisibleGrip(boolean highDetail,
            @Local(argsOnly = true) ItemDisplayContext context, @Local(argsOnly = true) PoseStack pose,
            @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) GunDisplayInstance display) {
        var player = PlayerSupportPose.drawing;
        if (highDetail || context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || player == null
                || !player.holds(stack)) return highDetail;
        var view = pose.last().pose();
        float distanceSquared = view.m30()*view.m30() + view.m31()*view.m31() + view.m32()*view.m32();
        if (distanceSquared > 16*16) return false;
        // Some LOD meshes omit the grip mount entirely. Use the complete held model
        // nearby only when it can actually supply that missing mount.
        var lod = display.getExternalLodModel();
        if (lod == null || lod.getLeft().displayInstance().attachmentPosition(AttachmentType.GRIP) >= 0) return false;
        var detailed = display.getExternalGunModel();
        return detailed != null && detailed.displayInstance().attachmentPosition(AttachmentType.GRIP) >= 0;
    }
}
