package dk.reforged.salvage;

import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Collection;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;

public final class SalvageMenu extends AbstractContainerMenu {
    static final int FIRST_PREVIEW=37, COLUMNS=7, VISIBLE_ROWS=2;
    static final int PREVIEW_SIZE=COLUMNS*VISIBLE_ROWS;
    private final SimpleContainer preview=new SimpleContainer(PREVIEW_SIZE);
    final DataSlot firstRow=DataSlot.standalone(), totalRows=DataSlot.standalone(), available=DataSlot.standalone();
    private Collection<RecipeHolder<?>> recipeSnapshot;
    private MaterialPrices prices;
    private SalvageQuote cached=SalvageQuote.EMPTY;
    private ItemStack previous=ItemStack.EMPTY;
    private final SimpleContainer input = new SimpleContainer(1);
    private final ContainerLevelAccess access;
    private final Inventory inventory;

    public SalvageMenu(int id, Inventory inventory) { this(id, inventory, ContainerLevelAccess.NULL); }
    SalvageMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(SalvageMod.MENU.get(), id);
        this.access = access;
        this.inventory = inventory;
        addSlot(new Slot(input, 0, 10, 43) {
            @Override public boolean mayPlace(ItemStack stack) { return SalvageQuote.accepts(stack); }
            @Override public int getMaxStackSize() { return 1; }
        });
        for (int row=0; row<3; row++)
            for (int col=0; col<9; col++) addSlot(new Slot(inventory, 9+row*9+col, 10+18*col, 117+18*row));
        for (int col=0; col<9; col++) addSlot(new Slot(inventory, col, 10+18*col, 175));
        for (int i=0;i<PREVIEW_SIZE;i++) addSlot(new Slot(preview,i,44+18*(i%COLUMNS),34+18*(i/COLUMNS)) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean mayPickup(Player who) { return false; }
        });
        addDataSlot(firstRow);
        addDataSlot(totalRows);
        addDataSlot(available);
    }

    private void refreshQuote() {
        var held=input.getItem(0);
        var level=inventory.player.level();
        var recipes=level.getRecipeManager().getRecipes();
        if (recipeSnapshot==recipes && ItemStack.matches(previous,held)) return;
        if (!held.isEmpty() && (prices==null || recipes!=recipeSnapshot)) prices=new MaterialPrices(level);
        else if (recipes!=recipeSnapshot) prices=null;
        recipeSnapshot=recipes;
        previous=held.copy();
        cached=held.isEmpty() ? SalvageQuote.EMPTY : SalvageQuote.calculate(held,inventory.player,prices);
        available.set(cached.valid()?1:0);
        totalRows.set((cached.returns().size()+COLUMNS-1)/COLUMNS);
        firstRow.set(0);
        fillPreview();
    }

    private void fillPreview() {
        for (int i=0;i<PREVIEW_SIZE;i++) {
            int n=firstRow.get()*COLUMNS+i;
            preview.setItem(i,n<cached.returns().size()?cached.returns().get(n).copy():ItemStack.EMPTY);
        }
    }

    @Override public void broadcastChanges() {
        if (!inventory.player.level().isClientSide) refreshQuote();
        super.broadcastChanges();
    }

    @Override public void clicked(int slot, int button, ClickType click, Player player) {
        if (slot<FIRST_PREVIEW) super.clicked(slot,button,click,player);
    }

    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot) {
        return slot.container!=preview && super.canTakeItemForPickAll(stack,slot);
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (player.level().isClientSide || !stillValid(player) || player != inventory.player) return false;
        refreshQuote();
        if (button==1 || button==2) {
            int next=firstRow.get()+(button==1?-1:1);
            if (next<0 || next>totalRows.get()-VISIBLE_ROWS) return false;
            firstRow.set(next);
            fillPreview();
            broadcastChanges();
            return true;
        }
        if (button!=0 || !cached.valid()) return false;
        var returns=cached.returns();
        var space = new SimpleContainer(inventory.items.size());
        for (int i=0; i<space.getContainerSize(); i++) space.setItem(i, inventory.items.get(i).copy());
        for (var stack : returns) {
            if (!space.addItem(stack.copy()).isEmpty()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("field_salvage.full"), true);
                return false;
            }
        }
        cached.saveCredit(player);
        input.removeItem(0, 1);
        for (var stack : returns) inventory.placeItemBackInInventory(stack);
        access.execute((level,pos) -> level.playSound(null,pos,SoundEvents.GRINDSTONE_USE,net.minecraft.sounds.SoundSource.BLOCKS,0.7f,1f));
        broadcastChanges();
        return true;
    }

    @Override public boolean stillValid(Player player) { return stillValid(access, player, SalvageMod.BENCH.get()); }

    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) clearContainer(player, input);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index<0 || index>=FIRST_PREVIEW) return ItemStack.EMPTY;
        var slot = slots.get(index);
        var stack = slot.getItem();
        var before = stack.copy();
        if (stack.isEmpty() || (index == 0 ? !moveItemStackTo(stack,1,37,true) :
                !slots.get(0).mayPlace(stack) || !moveItemStackTo(stack,0,1,false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack);
        return before;
    }
}
