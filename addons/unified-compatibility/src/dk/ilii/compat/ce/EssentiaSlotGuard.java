package dk.ilii.compat.ce;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Implemented by the CE mixin at load time; no upstream files are changed. */
public interface EssentiaSlotGuard {
    boolean ilii$ceAllowsEssentiaSlot(Slot slot, ItemStack stack);
}
