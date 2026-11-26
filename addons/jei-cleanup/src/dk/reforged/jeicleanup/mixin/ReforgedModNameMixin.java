package dk.reforged.jeicleanup.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Display branding for our datapack namespace; all ingredient/recipe IDs stay intact. */
@Mixin(targets = "mezz.jei.library.helpers.ModIdHelper", remap = false)
public abstract class ReforgedModNameMixin {
    @Inject(method = "getModNameForModId(Ljava/lang/String;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void reforged$displayPackName(String modId, CallbackInfoReturnable<String> cir) {
        if ("reforged".equals(modId)) {
            cir.setReturnValue("IL2:Reforged");
        }
    }
}
