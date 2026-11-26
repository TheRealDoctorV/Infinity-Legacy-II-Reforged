package reforged.builder.mixin;

import igentuman.mbtool.client.gui.MultiblockButton;
import igentuman.mbtool.client.screen.MultibuilderSelectStructureScreen;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import reforged.builder.Owners;
import java.util.*;

@Mixin(value=MultibuilderSelectStructureScreen.class, remap=false)
abstract class SelectorMixin extends Screen {
    protected SelectorMixin(Component title) { super(title); }
    @Shadow private List<MultiblockStructure> allStructures, filteredStructures;
    @Shadow private List<MultiblockButton> multiblockButtons;
    @Shadow private EditBox searchField;
    @Shadow private String currentFilter;
    @Shadow private Button prevButton, nextButton;
    @Shadow private void applyFilter() { throw new AssertionError(); }
    @Unique private final Map<MultiblockStructure,String> reforged$owners = new IdentityHashMap<>();
    @Unique private final List<Button> reforged$options = new ArrayList<>();
    @Unique private List<String> reforged$choices;
    @Unique private String reforged$selected = Owners.ALL;
    @Unique private int reforged$page;
    @Unique private boolean reforged$open;
    @Unique private MultiblockStructure reforged$duplicateFission;

    @Unique private void reforged$findDuplicate() {
        MultiblockStructure stock = null, sized = null;
        for (var shape : allStructures) {
            if ("mbtool.structure.mekanism_fission_reactor".equals(shape.getName())) stock = shape;
            if ("mbtool.structure.reforged_mekanism_fission_reactor".equals(shape.getName())) sized = shape;
        }
        // Compare the resolved states consumed by the builder, including each port's mode.
        reforged$duplicateFission = stock != null && sized != null &&
            stock.getWidth() == sized.getWidth() && stock.getHeight() == sized.getHeight() &&
            stock.getDepth() == sized.getDepth() && reforged$sameLayout(stock, sized) ? stock : null;
    }
    @Unique
    private static boolean reforged$sameLayout(MultiblockStructure a, MultiblockStructure b) {
        var positions = new HashSet<>(a.getBlocks().keySet());
        positions.addAll(b.getBlocks().keySet());
        for (var pos : positions) {
            var left = a.getBlocks().get(pos);
            var right = b.getBlocks().get(pos);
            if (left == right) continue;
            if ((left != null && !left.isAir()) || (right != null && !right.isAir())) return false;
        }
        return true;
    }

    @Unique private Button reforged$toggle;

    @Inject(method="init", at=@At("TAIL"))
    private void reforged$init(CallbackInfo ci) {
        reforged$open = false;
        reforged$options.clear();
        reforged$owners.clear();
        reforged$findDuplicate();
        TreeSet<String> available = new TreeSet<>(Comparator.<String,String>comparing(id -> Owners.label(id).getString(), String.CASE_INSENSITIVE_ORDER).thenComparing(Comparator.naturalOrder()));
        for (var shape : allStructures) {
            String id = Owners.owner(shape);
            reforged$owners.put(shape, id);
            if (Owners.available(id)) available.add(id);
        }
        reforged$choices = new ArrayList<>();
        reforged$choices.add(Owners.ALL);
        for (String id : available) {
            if (id.equals("mekanism")) {
                reforged$choices.add(id);
                reforged$choices.add(Owners.FAMILY);
            } else if (!Owners.matches(Owners.FAMILY, id)) {
                reforged$choices.add(id);
            }
        }
        if (!available.contains("mekanism") && available.stream().anyMatch(id -> Owners.matches(Owners.FAMILY, id))) {
            reforged$choices.add(Owners.FAMILY);
        }
        if (!reforged$choices.contains(reforged$selected)) reforged$selected = Owners.ALL;
        int x = prevButton.getRight() + 4, end = nextButton.getX() - 4;
        searchField.setX(x);
        searchField.setWidth(end - x - 86);
        searchField.setHint(Component.translatable("reforged_builder.search"));
        searchField.setValue(currentFilter);
        reforged$toggle = addRenderableWidget(Button.builder(reforged$caption(), b -> {
            if (reforged$open) reforged$close();
            else {
                reforged$page = Math.max(0, reforged$choices.indexOf(reforged$selected)) / 12;
                reforged$open = true;
                searchField.setFocused(false);
                reforged$showOptions();
            }
        }).bounds(end-82, searchField.getY()-1, 82, 18).build());
        applyFilter();
    }

    @Inject(method="applyFilter", at=@At(value="INVOKE", target="Ligentuman/mbtool/client/screen/MultibuilderSelectStructureScreen;updatePagination()V"))
    private void reforged$filter(CallbackInfo ci) {
        filteredStructures.removeIf(shape -> {
            String id = reforged$owners.computeIfAbsent(shape, Owners::owner);
            return shape == reforged$duplicateFission || !Owners.available(id) || !Owners.matches(reforged$selected, id);
        });
    }
    @Unique private Component reforged$caption() {
        if (Owners.FAMILY.equals(reforged$selected)) return Component.translatable("reforged_builder.mod", "Mekanism +");
        return Component.translatable("reforged_builder.mod", Owners.label(reforged$selected));
    }
    @Unique private void reforged$clearOptions() {
        reforged$options.forEach(this::removeWidget);
        reforged$options.clear();
    }
    @Unique private Button reforged$option(Component text, int x, int y, int w, Button.OnPress press) {
        var b = addRenderableWidget(new reforged.builder.ModChoice(text, x, y, w, press));
        reforged$options.add(b);
        return b;
    }
    @Unique private void reforged$showOptions() {
        reforged$clearOptions();
        for (var b : multiblockButtons) b.visible = false;
        prevButton.visible = nextButton.visible = false;
        searchField.setVisible(false);
        int x = (width - 196)/2, y = (height - 186)/2+20;
        for (int i=0; i<12 && 12*reforged$page+i<reforged$choices.size(); i++) {
            String id = reforged$choices.get(12*reforged$page+i);
            reforged$option(Owners.label(id), x+(i%2)*99, y+(i/2)*19, 97, b -> {
                reforged$selected = id;
                reforged$close();
            });
        }
        if (reforged$choices.size()>12) {
            reforged$option(Component.literal("<"),x,y+114,97,b -> { reforged$page--; reforged$showOptions(); }).active = reforged$page>0;
            reforged$option(Component.literal(">"),x+99,y+114,97,b -> { reforged$page++; reforged$showOptions(); }).active = (reforged$page+1)*12<reforged$choices.size();
        }
    }
    @Unique private void reforged$close() {
        reforged$open = false;
        reforged$clearOptions();
        prevButton.visible = nextButton.visible = true;
        searchField.setVisible(true);
        reforged$toggle.setMessage(reforged$caption());
        setFocused(reforged$toggle);
        applyFilter();
    }
    @Inject(method="mouseClicked", at=@At("HEAD"))
    private void reforged$focusSearch(double x, double y, int button, CallbackInfoReturnable<Boolean> ci) {
        if (!reforged$open && button == 0 && searchField.isMouseOver(x, y)) setFocused(searchField);
    }
    @Inject(method="keyPressed", at=@At("HEAD"), cancellable=true)
    private void reforged$escape(int key, int scan, int mods, CallbackInfoReturnable<Boolean> ci) {
        if (reforged$open && key==256) { reforged$close(); ci.setReturnValue(true); }
    }
}

