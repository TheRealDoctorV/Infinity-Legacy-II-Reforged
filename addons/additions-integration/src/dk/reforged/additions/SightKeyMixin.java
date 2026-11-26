package dk.reforged.additions;

import com.raiiiden.taczadditions.client.VariableZoomState;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=VariableZoomState.class, remap=false)
abstract class SightKeyMixin {
    @Shadow private static com.raiiiden.taczadditions.util.ScopeZoomBands.Bands bands;
    @Shadow private static net.minecraft.resources.ResourceLocation scopeId;
    @Shadow private static int lastZoomNumber;
    @Shadow private static float targetMagnification;
    @Shadow private static void clearDetent() { throw new AssertionError(); }

    @Inject(method="handleBuiltInZoomKey", at=@At("HEAD"), cancellable=true)
    private static void stepZoom(CallbackInfoReturnable<Boolean> result) {
        if (!TacZAdditionsConfig.COMMON.enableVariableZoom.get() || !InputExtraCheck.isInGame()) return;
        var player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || !(player.getMainHandItem().getItem() instanceof IGun)
                || !IClientPlayerGunOperator.fromLocalPlayer(player).isAim()) return;
        result.setReturnValue(true);
        VariableZoomState.tick();
        if (scopeId == null || bands == null || bands.isEmpty()) return;
        int[] views = com.tacz.guns.api.TimelessAPI.getClientAttachmentIndex(scopeId)
                .map(ClientAttachmentIndex::getViews).orElse(null);
        int viewCount = views == null ? 0 : views.length;
        int view = viewCount == 0 ? 0 : views[Math.floorMod(lastZoomNumber, viewCount)];
        float cap = TacZAdditionsConfig.COMMON.variableZoomMaxMagnification.get().floatValue();
        float lowest = Float.POSITIVE_INFINITY;
        float next = Float.POSITIVE_INFINITY;
        for (int i = 0; i < bands.levelCount(); i++) {
            if (viewCount > 0 && views[i % viewCount] != view) continue;
            float level = Math.min(bands.zoomFor(i), cap);
            lowest = Math.min(lowest, level);
            if (level > targetMagnification + 0.0001f) next = Math.min(next, level);
        }
        if (lowest == Float.POSITIVE_INFINITY) return;
        if (next == Float.POSITIVE_INFINITY) next = lowest;
        clearDetent();
        targetMagnification = next;
    }

    // Keep the optic housing at its authored FOV for the chosen view while scrolling within it.
    @Inject(method="viewsFovOverride", at=@At("HEAD"), cancellable=true)
    private static void keepFrame(ClientAttachmentIndex index, CallbackInfoReturnable<Float> result) {
        if (TacZAdditionsConfig.COMMON.enableVariableZoom.get()) result.setReturnValue(Float.NaN);
    }
}
