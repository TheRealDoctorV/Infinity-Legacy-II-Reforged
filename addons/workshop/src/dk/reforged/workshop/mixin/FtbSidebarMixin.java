package dk.reforged.workshop.mixin;

import dk.reforged.workshop.BenchOverlays;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.ftb.mods.ftblibrary.FTBLibraryClient", remap = false)
abstract class FtbSidebarMixin {
    @Inject(method = "areButtonsVisible", at = @At("HEAD"), cancellable = true)
    private static void workshopSidebar(Screen screen, CallbackInfoReturnable<Boolean> result) {
        if (BenchOverlays.hiddenOn(screen)) result.setReturnValue(false);
    }
}
