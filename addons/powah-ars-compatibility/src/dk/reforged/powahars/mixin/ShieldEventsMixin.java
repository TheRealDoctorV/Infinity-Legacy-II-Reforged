package dk.reforged.powahars.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "alexthw.ars_elemental.event.ShieldEvents", remap = false)
abstract class ShieldEventsMixin {
    @Inject(method = {"onBlockReactive"}, at = @At("HEAD"), cancellable = true, require = 1)
    private static void disableReactive(CallbackInfo callback) {
        callback.cancel();
    }
}
