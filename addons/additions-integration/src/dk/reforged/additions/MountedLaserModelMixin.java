package dk.reforged.additions;

import com.raiiiden.taczadditions.client.ClientLaserToggleState;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import dk.reforged.MountedLaser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockAttachmentModel.class, remap = false)
abstract class MountedLaserModelMixin {
    @Unique private static final String DRAW = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFLnet/minecraft/client/renderer/MultiBufferSource;)V";
    @Unique private List<BedrockPart> reforged$beamParts;
    @Unique private final List<BedrockPart> reforged$restore = new ArrayList<>();

    @Unique private void reforged$collect(BedrockPart part) {
        if ("laser_beam".equals(part.name) || "beam_illuminated".equals(part.name)) reforged$beamParts.add(part);
        for (var child : part.children) reforged$collect(child);
    }

    @Inject(method = DRAW, at = @At("HEAD"))
    private void hideBeam(ItemStack part, ItemStack gun, PoseStack poses, ItemDisplayContext context, RenderType type,
                          int light, int overlay, float scale, MultiBufferSource buffers, CallbackInfo callback) {
        if (gun == null || ClientLaserToggleState.isLaserEnabled(gun) || !MountedLaser.emitter(part)) return;
        if (reforged$beamParts == null) {
            reforged$beamParts = new ArrayList<>();
            var root = ((BedrockAttachmentModel)(Object)this).getRootNode();
            if (root != null) reforged$collect(root);
        }
        for (var beam : reforged$beamParts) if (beam.visible) {
            beam.visible = false;
            reforged$restore.add(beam);
        }
    }
    @Inject(method = DRAW, at = @At("RETURN"))
    private void restoreBeam(CallbackInfo callback) {
        for (var beam : reforged$restore) beam.visible = true;
        reforged$restore.clear();
    }
}
