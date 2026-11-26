package dk.reforged.placementhud.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "dev.kiyo.wallgun.client.PlacementClient", remap = false)
abstract class PlacementHelpMixin {
    // Wall Display 0.6.35 measures the wrapped text before calculating its right edge.
    // Keep that measurement so translated text and custom bindings fit at any GUI scale.
    @ModifyVariable(method = "render", at = @At("STORE"), index = 18, require = 1, allow = 1)
    private static int anchorHelpOnLeft(int originalRight, @Local(index = 16) int panelWidth) {
        return 13 + panelWidth;
    }
}
