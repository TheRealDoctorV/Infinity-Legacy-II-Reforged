package dk.ilii.compat.mixin;

import dk.ilii.compat.ce.EssentiaSlotGuard;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="appeng.menu.AEBaseMenu", remap=false)
public abstract class EssentiaBaseMenuMixin {
    @Inject(method="isValidForSlot(Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/item/ItemStack;)Z",
            at=@At("HEAD"), cancellable=true, require=1)
    private void ilii$ceSlotValidation(Slot slot, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if ((Object)this instanceof EssentiaSlotGuard guard && !guard.ilii$ceAllowsEssentiaSlot(slot,stack))
            result.setReturnValue(false);
    }
}
