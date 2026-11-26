package dk.reforged.powahars.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.common.event.ReactiveEvents", remap = false)
abstract class ReactiveEventsMixin {
    @Inject(method = {"castSpell", "leftClickAir"}, at = @At("HEAD"), cancellable = true, require = 2)
    private static void disableReactive(CallbackInfo callback) {
        callback.cancel();
    }
}
