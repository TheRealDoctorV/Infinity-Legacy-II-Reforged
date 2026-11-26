package dk.reforged.additions;

import com.raiiiden.taczadditions.util.LaserToggleData;
import dk.reforged.MountedLaser;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LaserToggleData.class, remap = false)
abstract class MountedLaserMixin {
    @Inject(method = "hasLaser", at = @At("RETURN"), cancellable = true)
    private static void includeOtherSlots(HolderLookup.Provider registry, ItemStack gun, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() && !MountedLaser.find(registry, gun).isEmpty()) result.setReturnValue(true);
    }
}
