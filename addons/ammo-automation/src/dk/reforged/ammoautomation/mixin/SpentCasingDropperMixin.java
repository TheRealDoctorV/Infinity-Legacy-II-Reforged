package dk.reforged.ammoautomation.mixin;

import com.tacz.guns.api.event.common.GunFireEvent;
import dk.reforged.ammoautomation.CasingPolicy;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.shod.createtaczammo.casing.SpentCasingDropper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Restricts only the addon's loot callback; it never cancels a TACZ shot. */
@Mixin(value = SpentCasingDropper.class, remap = false)
public abstract class SpentCasingDropperMixin {
    @Inject(method = "onGunFire", at = @At("HEAD"), cancellable = true)
    private static void reforged$skipSyntheticPlayers(GunFireEvent event, CallbackInfo ci) {
        if (event.getShooter() instanceof FakePlayer || event.isCanceled()) ci.cancel();
    }

    @Inject(method = "ammoIdOf", at = @At("RETURN"), cancellable = true)
    private static void reforged$excludeNonCasingAmmo(ItemStack gun, CallbackInfoReturnable<Optional<String>> cir) {
        Optional<String> ammo = cir.getReturnValue();
        if (ammo.isPresent() && !CasingPolicy.hasSpentCasing(ammo.get())) cir.setReturnValue(Optional.empty());
    }
}
