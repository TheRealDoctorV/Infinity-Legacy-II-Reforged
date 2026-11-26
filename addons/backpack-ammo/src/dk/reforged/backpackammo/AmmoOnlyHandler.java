package dk.reforged.backpackammo;

import com.tacz.guns.api.item.IAmmo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Loose cartridges only: TaCZ mutates ammo-box NBT directly, bypassing backpack saves. */
public final class AmmoOnlyHandler implements IItemHandler {
    private final IItemHandler source;
    public AmmoOnlyHandler(IItemHandler source) { this.source = source; }
    public int getSlots() { return source.getSlots(); }
    public ItemStack getStackInSlot(int slot) {
        ItemStack stack = source.getStackInSlot(slot);
        return stack.getItem() instanceof IAmmo ? stack : ItemStack.EMPTY;
    }
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return amount > 0 && !getStackInSlot(slot).isEmpty()
            ? source.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
    public int getSlotLimit(int slot) { return source.getSlotLimit(slot); }
    public boolean isItemValid(int slot, ItemStack stack) { return false; }
}
