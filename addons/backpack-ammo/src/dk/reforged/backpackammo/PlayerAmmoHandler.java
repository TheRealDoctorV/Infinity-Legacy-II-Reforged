package dk.reforged.backpackammo;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.PlayerInvWrapper;

/** Preserves PlayerInvWrapper identity so Curios for Ammo Box still finds the owner. */
public final class PlayerAmmoHandler extends PlayerInvWrapper {
    private final IItemHandler original;
    private final List<IItemHandler> backpacks;
    public PlayerAmmoHandler(Player player, IItemHandler original, List<IItemHandler> backpacks) {
        super(player.getInventory());
        this.original = original;
        this.backpacks = List.copyOf(backpacks);
    }
    public int getSlots() {
        int slots = original.getSlots();
        for (var bag : backpacks) slots += bag.getSlots();
        return slots;
    }
    private record Slot(IItemHandler handler, int index) {}
    private Slot resolve(int slot) {
        if (slot < 0) throw new IndexOutOfBoundsException(slot);
        if (slot < original.getSlots()) return new Slot(original, slot);
        slot -= original.getSlots();
        for (var bag : backpacks) {
            if (slot < bag.getSlots()) return new Slot(bag, slot);
            slot -= bag.getSlots();
        }
        throw new IndexOutOfBoundsException(slot);
    }
    public ItemStack getStackInSlot(int slot) { var s = resolve(slot); return s.handler.getStackInSlot(s.index); }
    public ItemStack extractItem(int slot, int amount, boolean simulate) { var s = resolve(slot); return s.handler.extractItem(s.index, amount, simulate); }
    public int getSlotLimit(int slot) { var s = resolve(slot); return s.handler.getSlotLimit(s.index); }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return slot >= 0 && slot < original.getSlots() ? original.insertItem(slot, stack, simulate) : stack;
    }
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < original.getSlots() && original.isItemValid(slot, stack);
    }
    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot < 0 || slot >= original.getSlots()) throw new UnsupportedOperationException("Backpack ammo is extract-only");
        if (original instanceof net.neoforged.neoforge.items.IItemHandlerModifiable modifiable) modifiable.setStackInSlot(slot, stack);
        else throw new UnsupportedOperationException("Original inventory is read-only");
    }
}
