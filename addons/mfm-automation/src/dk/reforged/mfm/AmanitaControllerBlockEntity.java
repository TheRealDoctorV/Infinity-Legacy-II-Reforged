package dk.reforged.mfm;

import com.leclowndu93150.thaumaturge.content.infusion.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.*;

public final class AmanitaControllerBlockEntity extends BlockEntity implements MenuProvider {
    public static final ResourceLocation RECIPE = ResourceLocation.parse("reforged:mfm_automation/amanita_ingot_infusion");
    private static final String[] INPUTS = {"minformax:frozen_crystal", "minformax:yinmin_ingot", "allthecompressed:emerald_block_2x"};
    private static final int[] COUNTS = {1,4,2};
    private static final String OUTPUT = "minformax:amanita_ingot";
    public static final int COMMISSION = 0, NO_ALTAR = 1, NO_INPUT = 2, OUTPUT_FULL = 3, RUNNING = 4,
            BLOCKED_PEDESTALS = 5, RESEARCH_LOCKED = 6, PAUSED = 7, RECIPE_CHANGED = 8, INTERRUPTED = 9;
    private UUID owner;
    private String approvedGate = "";
    private boolean ownedCycle;
    private int cooldown;
    private int status = COMMISSION;
    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot < 3 && stack.is(item(INPUTS[slot]).getItem()); }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 4; }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return slot < 3 ? inventory.insertItem(slot, stack, simulate) : stack; }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return slot == 3 ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
    };
    final ContainerData data = new ContainerData() {
        @Override public int get(int index) { return status; }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return 1; }
    };
    public AmanitaControllerBlockEntity(BlockPos pos, BlockState state) { super(MfmAutomation.INFUSION_ENTITY.get(), pos, state); }
    public IItemHandler automation() { return automation; }
    ItemStackHandler inventory() { return inventory; }
    public int status() { return status; }
    public boolean isCommissioned() { return owner != null; }
    private static ItemStack item(String id) { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))); }
    private InfusionJobRecipe recipe() {
        if (!(level instanceof ServerLevel)) return null;
        var holder = level.getRecipeManager().byKey(RECIPE).orElse(null);
        return holder != null && holder.value() instanceof InfusionJobRecipe infusion ? infusion : null;
    }
    private static String gate(InfusionJobRecipe recipe) { return recipe.researchGate().map(Object::toString).orElse("ungated"); }
    public boolean commission(Player player) {
        if (level == null || level.isClientSide || player.level() != level) return false;
        var recipe = recipe();
        if (recipe == null) { setStatus(RECIPE_CHANGED); return false; }
        if (!recipe.doesPassGate(player)) { setStatus(RESEARCH_LOCKED); return false; }
        owner = player.getUUID(); approvedGate = gate(recipe); setChanged();
        if (ownedCycle && level.getBlockEntity(worldPosition.above(3)) instanceof BlockEntityInfusionMatrix matrix
                && !matrix.isCrafting() && level.getBlockEntity(worldPosition.above()) instanceof BlockEntityPedestal centre
                && centre.getItem().isEmpty()) ownedCycle = false;
        setStatus(NO_ALTAR); return true;
    }
    public static void serverTick(Level level, BlockPos pos, BlockState state, AmanitaControllerBlockEntity entity) {
        if (level.isClientSide || entity.isRemoved()) return;
        if (entity.cooldown-- > 0) return;
        entity.cooldown = 19;
        entity.processOne();
    }
    private void processOne() {
        if (owner == null) { setStatus(COMMISSION); return; }
        var recipe = recipe();
        if (recipe == null || !approvedGate.equals(gate(recipe))) { setStatus(RECIPE_CHANGED); return; }
        BlockPos matrixPos = worldPosition.above(3);
        if (!level.hasChunkAt(matrixPos) || !(level.getBlockEntity(matrixPos) instanceof BlockEntityInfusionMatrix matrix)
                || !MatrixEnvironment.validLocation(level, matrixPos)
                || !(level.getBlockEntity(worldPosition.above()) instanceof BlockEntityPedestal centre)) { setStatus(NO_ALTAR); return; }
        if (matrix.isCrafting()) { setStatus(ownedCycle ? RUNNING : BLOCKED_PEDESTALS); return; }
        ItemStack output = item(OUTPUT), current = centre.getItem();
        // A genuine completed native output stays on the centre if our buffer is full.
        if (!current.isEmpty() && ItemStack.isSameItemSameComponents(current, output)) {
            if (!outputFits(current)) { setStatus(OUTPUT_FULL); return; }
            ItemStack combined = inventory.getStackInSlot(3).copy();
            if (combined.isEmpty()) combined = current.copy(); else combined.grow(current.getCount());
            inventory.setStackInSlot(3, combined); centre.setItem(ItemStack.EMPTY);
            ownedCycle = false; setChanged(); current = ItemStack.EMPTY;
        }
        if (ownedCycle) { setStatus(INTERRUPTED); return; }
        if (level.hasNeighborSignal(worldPosition)) { setStatus(PAUSED); return; }
        if (!outputFits(output)) { setStatus(OUTPUT_FULL); return; }
        var env = MatrixEnvironment.survey(level, matrixPos);
        var pedestals = new ArrayList<BlockEntityPedestal>();
        for (BlockPos position : env.pedestals()) {
            if (!level.hasChunkAt(position) || !(level.getBlockEntity(position) instanceof BlockEntityPedestal pedestal)
                    || !pedestal.getItem().isEmpty()) { setStatus(BLOCKED_PEDESTALS); return; }
            pedestals.add(pedestal);
        }
        if (!current.isEmpty() || pedestals.size() < 6) { setStatus(BLOCKED_PEDESTALS); return; }
        for (int slot = 0; slot < 3; slot++) {
            var stack = inventory.getStackInSlot(slot);
            if (stack.getCount() < COUNTS[slot] || !stack.is(item(INPUTS[slot]).getItem())) { setStatus(NO_INPUT); return; }
        }
        List<ItemStack> parts = new ArrayList<>();
        for (int i = 0; i < 6; i++) parts.add(item(INPUTS[i < 4 ? 1 : 2]));
        var input = new InfusionInput(item(INPUTS[0]), parts);
        if (!recipe.matches(input, level) || !ItemStack.matches(recipe.jobResult(input, level.random, level.registryAccess()), output)
                || !((Object)matrix instanceof MatrixAutomationBridge bridge)) { setStatus(RECIPE_CHANGED); return; }
        // All preconditions are checked first. Staging and native start happen on one server thread.
        centre.setItem(input.catalyst().copy());
        for (int i = 0; i < 6; i++) pedestals.get(i).setItem(parts.get(i).copy());
        if (!bridge.reforgedMfm$startCommissionedJob(recipe, owner)) {
            centre.setItem(ItemStack.EMPTY);
            for (int i = 0; i < 6; i++) pedestals.get(i).setItem(ItemStack.EMPTY);
            setStatus(RECIPE_CHANGED); return;
        }
        for (int slot = 0; slot < 3; slot++) inventory.extractItem(slot, COUNTS[slot], false);
        ownedCycle = true; setChanged(); setStatus(RUNNING);
    }
    private boolean outputFits(ItemStack output) {
        ItemStack stored = inventory.getStackInSlot(3);
        return (stored.isEmpty() || ItemStack.isSameItemSameComponents(stored, output))
                && stored.getCount() + output.getCount() <= Math.min(output.getMaxStackSize(), inventory.getSlotLimit(3));
    }
    private void setStatus(int status) {
        this.status = status;
        if (level == null) return;
        boolean running = status == RUNNING;
        if (getBlockState().getValue(AmanitaControllerBlock.ACTIVE) != running)
            level.setBlock(worldPosition, getBlockState().setValue(AmanitaControllerBlock.ACTIVE, running), 3);
    }
    public void dropContents() {
        if (level == null || level.isClientSide) return;
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
            if (!stack.isEmpty()) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
        }
        // Items already staged remain in the real altar. Native matrix NBT owns any active job.
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        if (owner != null) tag.putUUID("owner", owner);
        tag.putString("approved_gate", approvedGate); tag.putBoolean("owned_cycle", ownedCycle);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        approvedGate = tag.getString("approved_gate"); ownedCycle = tag.getBoolean("owned_cycle");
    }
    @Override public Component getDisplayName() { return Component.translatable("block.reforged_mfm.amanita_infusion_controller"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new AmanitaControllerMenu(id, inventory, this); }
}
