package dk.reforged.workshop.mixin;

import dk.reforged.workshop.BenchOverlays;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Optional;

@Pseudo
@Mixin(targets = "mezz.jei.library.gui.helpers.ScreenHelper", remap = false)
abstract class JeiScreenMixin {
    @Inject(method = "getGuiProperties", at = @At("HEAD"), cancellable = true)
    private void workshopProperties(Screen screen, CallbackInfoReturnable<Optional<?>> result) {
        if (BenchOverlays.hiddenOn(screen)) result.setReturnValue(Optional.empty());
    }
}
