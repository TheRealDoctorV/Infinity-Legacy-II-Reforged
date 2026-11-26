package reforged.display.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.teamabnormals.upgrade_aquatic.client.model.UAGlowSquidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.GlowSquid;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import reforged.display.ThermalBody;

@Pseudo
@Mixin(targets="com.teamabnormals.upgrade_aquatic.client.renderer.entity.layers.GlowSquidRenderLayer",remap=false)
abstract class GlowSquidHeatMixin {
    @Shadow @Final private UAGlowSquidModel<?> model;

    @Inject(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/GlowSquid;FFFFFF)V",at=@At("TAIL"))
    private void captureAnimatedModel(PoseStack pose, MultiBufferSource buffers, int light, GlowSquid squid,
            float walk, float speed, float partialTick, float age, float yaw, float pitch, CallbackInfo ci) {
        var mask = ThermalBody.mask(squid);
        // Upgrade Aquatic sends its normal draw straight to the sprite atlas. The
        // model here already has the animation and transforms used by that draw.
        if (mask != null) model.root().render(pose, mask, light, OverlayTexture.NO_OVERLAY);
    }
}
