package reforged.scale.mixin;

import reforged.scale.DisplayScale;

import com.tacz.guns.client.resource.pojo.TransformScale;
import dev.kiyo.wallgun.client.GunMeshes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value=GunMeshes.class,remap=false)
abstract class WallScaleMixin {
    @ModifyArg(method="bake", at=@At(value="INVOKE",
        target="Lcom/tacz/guns/client/renderer/item/GunItemTransforms;apply(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/tacz/guns/client/resource/pojo/TransformScale;Lcom/tacz/guns/client/model/BedrockGunModel;Lcom/mojang/blaze3d/vertex/PoseStack;)V"),index=1)
    private static TransformScale followDropScale(TransformScale authorScale) {
        return new DisplayScale(authorScale.getGround());
    }
}

