package reforged.builder.mixin;

import igentuman.mbtool.client.DismantleHandler;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DismantleHandler.class, remap = false)
abstract class DismantleHudMixin {
    @Inject(method = "onRenderGuiLayer", at = @At("HEAD"), cancellable = true)
    private static void drawOnce(RenderGuiLayerEvent.Post event, CallbackInfo ci) {
        if (!VanillaGuiLayers.CROSSHAIR.equals(event.getName())) ci.cancel();
    }
}
