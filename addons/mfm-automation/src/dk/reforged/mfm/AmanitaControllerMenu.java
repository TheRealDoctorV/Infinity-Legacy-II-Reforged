package dk.reforged.mfm;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class AmanitaControllerMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;
    public AmanitaControllerMenu(int id, Inventory player) { this(id, player, new ItemStackHandler(4), new SimpleContainerData(1), ContainerLevelAccess.NULL); }
    AmanitaControllerMenu(int id, Inventory player, AmanitaControllerBlockEntity entity) {
        this(id, player, entity.inventory(), entity.data, ContainerLevelAccess.create(entity.getLevel(), entity.getBlockPos()));
    }
    private AmanitaControllerMenu(int id, Inventory player, ItemStackHandler inventory, ContainerData data, ContainerLevelAccess access) {
        super(MfmAutomation.INFUSION_MENU.get(), id); this.access = access; this.data = data; addDataSlots(data);
        for (int i = 0; i < 3; i++) addSlot(new SlotItemHandler(inventory, i, 26 + 22 * i, 31));
        addSlot(new SlotItemHandler(inventory, 3, 134, 31) { @Override public boolean mayPlace(ItemStack stack) { return false; } });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(player, col + row * 9 + 9, 8 + col * 18, 91 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 8 + col * 18, 149));
    }
    public int status() { return data.get(0); }
    @Override public boolean stillValid(Player player) { return stillValid(access, player, MfmAutomation.INFUSION.get()); }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem(), copy = original.copy();
        if (index < 4) { if (!moveItemStackTo(original, 4, slots.size(), true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(original, 0, 3, false)) return ItemStack.EMPTY;
        if (original.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (original.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, original); return copy;
    }
}
