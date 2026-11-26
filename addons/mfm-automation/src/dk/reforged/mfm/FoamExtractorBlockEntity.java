package dk.reforged.mfm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import rewqazwas.minformax.block.entity.EternalGeneratorBlockEntity;
import rewqazwas.minformax.registry.ModItems;

public final class FoamExtractorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int OVERLOAD_COST = 5120;
    public static final int INTERVAL_TICKS = 20;
    public static final int NO_GENERATOR = 0, NO_INPUT = 1, LOW_OVERLOAD = 2, OUTPUT_FULL = 3, RUNNING = 4;
    private int cooldown;
    private int status = NO_GENERATOR;
    private int availableOverload;
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && stack.is(ModItems.QUANTUM_INGOT.get()); }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    // A separate view prevents pipes and hoppers from bypassing either slot's direction.
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? inventory.insertItem(slot, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
    };
    final ContainerData data = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) { case 0 -> status; case 1 -> availableOverload & 65535; case 2 -> availableOverload >>> 16; default -> 0; };
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return 3; }
    };

    public FoamExtractorBlockEntity(BlockPos pos, BlockState state) { super(MfmAutomation.EXTRACTOR_ENTITY.get(), pos, state); }
    public IItemHandler automation() { return automation; }
    ItemStackHandler inventory() { return inventory; }
    public int status() { return status; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FoamExtractorBlockEntity extractor) {
        if (level.isClientSide || extractor.isRemoved()) return;
        if (extractor.cooldown > 0) { extractor.cooldown--; return; }
        extractor.cooldown = INTERVAL_TICKS - 1;
        extractor.processOne();
    }
    /** One server-thread transaction. All failing conditions are checked before any resource is consumed. */
    private void processOne() {
        EternalGeneratorBlockEntity generator = null;
        availableOverload = 0;
        for (Direction side : Direction.values()) {
            BlockPos adjacent = worldPosition.relative(side);
            if (!level.hasChunkAt(adjacent)) continue;
            if (level.getBlockEntity(adjacent) instanceof EternalGeneratorBlockEntity found && !found.isRemoved()) {
                if (generator == null || found.getOverload() > generator.getOverload()) generator = found;
            }
        }
        if (generator == null) { setStatus(NO_GENERATOR); return; }
        availableOverload = generator.getOverload();
        ItemStack input = inventory.getStackInSlot(0);
        if (input.isEmpty() || !input.is(ModItems.QUANTUM_INGOT.get())) { setStatus(NO_INPUT); return; }
        ItemStack foam = new ItemStack(ModItems.QUANTUM_FOAM.get());
        ItemStack output = inventory.getStackInSlot(1);
        if (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, foam)
                || output.getCount() >= Math.min(output.getMaxStackSize(), inventory.getSlotLimit(1)))) {
            setStatus(OUTPUT_FULL); return;
        }
        if (generator.getOverload() < OVERLOAD_COST) { setStatus(LOW_OVERLOAD); return; }
        // No callbacks, external handlers or async work between preflight and commit.
        generator.consumeOverload(OVERLOAD_COST);
        generator.setChanged();
        ItemStack remaining = input.copy();
        remaining.shrink(1);
        inventory.setStackInSlot(0, remaining);
        if (!output.isEmpty()) { foam = output.copy(); foam.grow(1); }
        inventory.setStackInSlot(1, foam);
        availableOverload = generator.getOverload();
        setChanged();
        setStatus(RUNNING);
    }
    private void setStatus(int value) {
        status = value;
        boolean active = value == RUNNING;
        BlockState state = getBlockState();
        if (state.getValue(FoamExtractorBlock.ACTIVE) != active)
            level.setBlock(worldPosition, state.setValue(FoamExtractorBlock.ACTIVE, active), 3);
    }
    public void dropContents() {
        if (level == null || level.isClientSide) return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack contents = inventory.getStackInSlot(slot);
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
            if (!contents.isEmpty()) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), contents);
        }
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("cooldown", cooldown);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        cooldown = Math.clamp(tag.getInt("cooldown"), 0, INTERVAL_TICKS - 1);
    }
    @Override public Component getDisplayName() { return Component.translatable("block.reforged_mfm.foam_extractor"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new FoamExtractorMenu(id, inventory, this); }
}
