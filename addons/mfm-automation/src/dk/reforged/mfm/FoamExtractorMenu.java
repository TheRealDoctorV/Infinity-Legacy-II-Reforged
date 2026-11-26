package dk.reforged.mfm;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class FoamExtractorMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;
    public FoamExtractorMenu(int id, Inventory player) { this(id, player, new ItemStackHandler(2), new SimpleContainerData(3), ContainerLevelAccess.NULL); }
    FoamExtractorMenu(int id, Inventory player, FoamExtractorBlockEntity entity) {
        this(id, player, entity.inventory(), entity.data, ContainerLevelAccess.create(entity.getLevel(), entity.getBlockPos()));
    }
    private FoamExtractorMenu(int id, Inventory player, ItemStackHandler inventory, ContainerData data, ContainerLevelAccess access) {
        super(MfmAutomation.EXTRACTOR_MENU.get(), id);
        this.access = access;
        this.data = data;
        addDataSlots(data);
        addSlot(new SlotItemHandler(inventory, 0, 44, 31));
        addSlot(new SlotItemHandler(inventory, 1, 116, 31) { @Override public boolean mayPlace(ItemStack stack) { return false; } });
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++)
            addSlot(new Slot(player, column + row * 9 + 9, 8 + column * 18, 91 + row * 18));
        for (int column = 0; column < 9; column++) addSlot(new Slot(player, column, 8 + column * 18, 149));
    }
    public int status() { return data.get(0); }
    public int overload() { return (data.get(1) & 65535) | ((data.get(2) & 65535) << 16); }
    @Override public boolean stillValid(Player player) { return stillValid(access, player, MfmAutomation.EXTRACTOR.get()); }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem(), copy = original.copy();
        if (index < 2) {
            if (!moveItemStackTo(original, 2, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(original, 0, 1, false)) return ItemStack.EMPTY;
        if (original.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (original.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, original);
        return copy;
    }
}
