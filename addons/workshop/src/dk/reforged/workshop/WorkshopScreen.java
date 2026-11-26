package dk.reforged.workshop;

import com.tacz.guns.client.gui.GunSmithTableScreen;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.ClientAssetsManager;
import net.minecraft.ChatFormatting;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.inventory.GunSmithTableMenu;
import com.tacz.guns.network.message.ClientMessageCraft;
import dk.reforged.workshop.mixin.SmithAccess;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;

public final class WorkshopScreen extends GunSmithTableScreen {
    private static final int INK = 0xFF18201D, PANEL = 0xFF26322E, SURFACE = 0xFF33413A,
            WHITE = 0xFFF6F1DE, MUTED = 0xFFC4C7B7, GOLD = 0xFFF2C883,
            GREEN = 0xFF9ED7AD, RED = 0xFFFFA494;
    private record Entry(RecipeHolder<GunSmithTableRecipe> recipe, ResourceLocation tab,
                         String name, String search) {}
    private final List<Entry> catalog = new ArrayList<>();
    private List<Entry> results = List.of();
    private final List<ResourceLocation> categories = new ArrayList<>();
    private ResourceLocation category;
    private String query = "";
    private boolean choosingCategory, choosingPack;
    private int categoryStart, packStart;
    private final List<String> packs = new ArrayList<>();
    private String pack;
    private int start, left, right, top, bottom, split, listY, detailY, rows;
    private int materialColumns;
    private float materialScale;
    private boolean thumbnail;
    private EditBox search;
    private Action craft, previous, next, cat;
    private final List<Action> rowButtons = new ArrayList<>();
    private final List<Action> categoryButtons = new ArrayList<>();
    private final ModelViewport preview = new ModelViewport();
    private int listLeft, railStart;
    private boolean wide;
    private Component tableName;
    private Action railPrev, railNext;
    private SmithAccess nativeData() { return (SmithAccess)(Object)this; }
    private static Component label(String key, Object... args) {
        return Component.translatable("workshop.reforged." + key, args);
    }

    public WorkshopScreen(GunSmithTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public void init() {
        imageWidth = 344;
        imageHeight = 186;
        super.init();
        clearWidgets();
        rowButtons.clear();
        int w = Math.round(Math.min(704, width - 12) * .8f);
        int h = Math.round(Math.min(360, height - 12) * .8f);
        left = leftPos = (width - w) / 2;
        top = topPos = (height - h) / 2;
        right = left + w;
        bottom = top + h;
        imageWidth = w;
        imageHeight = h;
        wide = w >= 420;
        listLeft = wide ? left + Math.clamp(w / 5,90,126) : left;
        split = listLeft + (right-listLeft) * 43 / 100;
        listY = top + (wide ? 58 : 73);
        tableName = TimelessAPI.getCommonBlockIndex(menu.getBlockId())
                .map(b -> (Component) Component.translatable(b.getPojo().getName())).orElse(title);
        rows = Math.max(1, (bottom - 23 - listY) / 20);
        var old = nativeData().workshopSelected();
        catalog.clear();
        categories.clear();
        for (var group : nativeData().workshopTabs().keySet()) {
            var ids = nativeData().workshopRecipes().getOrDefault(group, List.of());
            if (ids.isEmpty()) continue;
            categories.add(group);
            for (var id : ids) {
                var holder = nativeData().workshopLookup(id);
                if (holder == null) continue;
                var name = ChatFormatting.stripFormatting(holder.value().getOutput().getHoverName().getString());
                catalog.add(new Entry(holder, group, name, (name + " " + id).toLowerCase(Locale.ROOT)));
            }
        }
        packs.clear();
        catalog.stream().map(e -> e.recipe.id().getNamespace()).distinct().sorted().forEach(packs::add);
        if (!packs.contains(pack)) pack = null;
        if (!categories.contains(category)) category = null;
        var filters = nativeData().workshopFilters();
        action(right - 159, top + 4, 68, 15, label(filters.isByHandSelected() ? "hand" : "allItems"), () -> {
            filters.setByHandSelected(!filters.isByHandSelected());
            init();
        });
        packButton = action(right - 87, top + 4, 81, 15, label("classic"), () -> {
            choosingPack = !choosingPack;
            choosingCategory = false;
            packStart = (packs.indexOf(pack) + 1) / rows * rows;
            syncRows();
        });
        search = addRenderableWidget(new EditBox(font, listLeft + 7, top + 30, split - listLeft - 14, 16, label("search")));
        search.setMaxLength(80);
        search.setHint(label("search"));
        search.setValue(query);
        search.setResponder(text -> {query = text; choosingCategory = choosingPack = false; start = 0; filter(null);});
        cat = action(left + 8, top + 48, split - left - 16, 18, Component.empty(), () -> {
            choosingCategory = !choosingCategory;
            choosingPack = false;
            categoryStart = (categories.indexOf(category) + 1) / rows * rows;
            syncRows();
        });
        cat.visible = !wide;
        categoryButtons.clear();
        if (wide) {
            choosingCategory = false;
            int slots = Math.max(1,(bottom-top-67)/19);
            for (int i=0; i<slots; i++) {
                final int slot=i;
                var item=action(left+4,top+46+i*19,listLeft-left-8,18,Component.empty(),() -> {
                    int index=railStart+slot;
                    choosingPack=false;
                    category=index==0?null:categories.get(index-1);
                    filter(null);
                });
                item.recipeRow=true;
                categoryButtons.add(item);
            }
            railPrev=action(left+5,bottom-19,24,15,Component.literal("‹"),()->scrollRail(-slots));
            railNext=action(listLeft-29,bottom-19,24,15,Component.literal("›"),()->scrollRail(slots));
        }
        for (int i = 0; i < rows; i++) {
            final int index = i;
            Action row = action(listLeft + 5, listY + i * 20, split - listLeft - 10, 19, Component.empty(),
                    () -> {
                        if (choosingPack) {
                            int position = packStart + index;
                            pack = position == 0 ? null : packs.get(position - 1);
                            choosingPack = false;
                            filter(null);
                        } else if (choosingCategory) {
                            int position = categoryStart + index;
                            category = position == 0 ? null : categories.get(position - 1);
                            choosingCategory = false;
                            filter(null);
                        } else select(results.get(start + index).recipe());
                    });
            row.recipeRow = true;
            rowButtons.add(row);
        }
        previous = action(listLeft + 6, bottom - 19, 23, 15, Component.literal("‹"), () -> page(-rows));
        next = action(split - 29, bottom - 19, 23, 15, Component.literal("›"), () -> page(rows));
        craft = action(split + 8, bottom - 27, right - split - 16, 21, label("craft"), this::craftSelected);
        craft.primary = true;
        filter(old == null ? null : old.id());
    }

    private void filter(ResourceLocation wanted) {
        String needle = query.strip().toLowerCase(Locale.ROOT);
        results = catalog.stream().filter(e -> (category == null || category.equals(e.tab))
                && (pack == null || pack.equals(e.recipe.id().getNamespace())) && e.search.contains(needle)).toList();
        int pos = 0;
        if (wanted != null) for (int i = 0; i < results.size(); i++)
            if (results.get(i).recipe.id().equals(wanted)) { pos = i; break; }
        start = (pos / rows) * rows;
        select(results.isEmpty() ? null : results.get(pos).recipe);
        syncRows();
    }

    private void page(int amount) {
        if (choosingPack) packStart = Math.clamp(packStart + amount, 0, packs.size()/rows*rows);
        else if (choosingCategory) categoryStart = Math.clamp(categoryStart + amount, 0, categories.size()/rows*rows);
        else start = Math.clamp(start + amount, 0, Math.max(0, (results.size()-1)/rows*rows));
        syncRows();
    }

    private Action packButton;
    private Component packName(String id) {
        if (id == null) return label("allPacks");
        var info = ClientAssetsManager.INSTANCE.getPackInfo(id);
        return info == null ? Component.literal(id) : Component.translatable(info.getName());
    }
    private int listOffset() { return choosingPack ? packStart : choosingCategory ? categoryStart : start; }
    private int listSize() { return choosingPack ? packs.size()+1 : choosingCategory ? categories.size()+1 : results.size(); }
    private void syncRows() {
        if (wide) scrollRail(0);
        packButton.setMessage(pack == null ? label("classic") : packName(pack));
        packButton.highlight = choosingPack || pack != null;
        cat.setMessage(choosingCategory ? label("categories") : category == null ? label("all") :
                nativeData().workshopTabs().get(category).getName().copy().append("  ▾"));
        int offset = listOffset();
        int size = listSize();
        for (int i=0; i<rows; i++) {
            var button = rowButtons.get(i);
            int index = offset + i;
            button.visible = index < size;
            button.entry = button.visible && !choosingCategory && !choosingPack ? results.get(index) : null;
            if (!button.visible) continue;
            button.highlight = false;
            if (choosingPack) {
                String key = index == 0 ? null : packs.get(index-1);
                button.icon = ItemStack.EMPTY;
                button.highlight = Objects.equals(pack,key);
                button.setMessage(packName(key));
            } else if (choosingCategory) {
                var tab = index == 0 ? null : nativeData().workshopTabs().get(categories.get(index - 1));
                button.icon = tab == null ? ItemStack.EMPTY : tab.icon();
                button.setMessage(tab == null ? label("everything") : tab.getName());
            } else {
                button.icon = button.entry.recipe.value().getOutput();
                button.setMessage(Component.literal(button.entry.name));
            }
        }
        previous.active = offset > 0;
        next.active = offset + rows < size;
    }

    private void scrollRail(int amount) {
        int size=categoryButtons.size();
        railStart=Math.clamp(railStart+amount,0,Math.max(0,categories.size()+1-size));
        for(int i=0;i<size;i++){
            int index=i+railStart;
            Action b=categoryButtons.get(i);
            b.visible=index<=categories.size();
            if (!b.visible) continue;
            var key=index==0 ? null : categories.get(index-1);
            var tab=key==null ? null : nativeData().workshopTabs().get(key);
            b.setMessage(tab==null ? label("everything") : tab.getName());
            b.icon=tab==null ? ItemStack.EMPTY : tab.icon();
            b.highlight=Objects.equals(category,key);
        }
        railPrev.visible=railNext.visible=categories.size()+1>size;
        railPrev.active=railStart>0;
        railNext.active=railStart+size<categories.size()+1;
    }

    private void select(RecipeHolder<GunSmithTableRecipe> recipe) {
        if (recipe != null) preview.frame(recipe.value().getOutput());
        nativeData().workshopSelect(recipe);
        layoutMaterials(recipe == null ? 0 : recipe.value().getInputs().size());
        updateIngredientCount();
    }

    @Override public void updateIngredientCount() {
        var selected = nativeData().workshopSelected();
        if (selected != null) nativeData().workshopCount(selected);
        if (craft != null) craft.active = ready();
    }

    @Override protected void containerTick() {
        super.containerTick();
        if (minecraft.player != null && minecraft.player.tickCount % 10 == 0) {
            updateIngredientCount();
        }
    }

    private int owned(int i) {
        var counts = nativeData().workshopCounts();
        return counts == null ? 0 : counts.get(i);
    }

    private boolean ready() {
        var selected = nativeData().workshopSelected();
        if (selected == null || minecraft.player == null) return false;
        if (minecraft.player.isCreative()) return true;
        var inputs = selected.value().getInputs();
        for (int i=0; i<inputs.size(); i++) if (owned(i) < inputs.get(i).getCount()) return false;
        return true;
    }

    private void craftSelected() {
        updateIngredientCount();
        if (ready()) PacketDistributor.sendToServer(new ClientMessageCraft(nativeData().workshopSelected().id(), menu.containerId));
    }

    private void layoutMaterials(int count) {
        int sheetBottom = bottom - 48;
        int preferredHeight = Math.clamp((imageHeight-124)*52/100, 41, 116);
        int freeHeight = sheetBottom - (top+59+23) - count*16;
        thumbnail = freeHeight < 32;
        preview.w = thumbnail ? 44 : right-split-16;
        preview.h = thumbnail ? 22 : Math.min(preferredHeight, freeHeight);
        preview.x = thumbnail ? right-preview.w-8 : split+8;
        preview.y = top + (thumbnail ? 24 : 59);
        detailY = preview.y + preview.h + (thumbnail ? 18 : 23);

        // Prefer one readable column. At small GUI sizes fit the whole grid in both axes.
        int gridWidth = right-split-18;
        materialColumns = 1;
        materialScale = 0;
        for (int cols=1; cols<=Math.max(1,count); cols++) {
            int lines=Math.max(1,Math.ceilDiv(count,cols));
            float scale=Math.min(1f,Math.min(gridWidth/(60f*cols),(sheetBottom-detailY)/(16f*lines)));
            if (scale>materialScale) {
                materialColumns=cols;
                materialScale=scale;
            }
            if (scale>=1f) break;
        }
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (preview.contains(x,y)) { preview.zoom(dy); return true; }
        if (wide && x>=left && x<listLeft && y>=top+24 && y<bottom) {scrollRail(dy>0?-1:1);return true;}
        if (dy == 0 || y < listY || y > bottom || x < left || x > right) return false;
        if (x >= split) return false;
        page(dy > 0 ? -rows : rows);
        return true;
    }

    @Override public boolean mouseClicked(double x,double y,int button) {
        if (preview.contains(x,y) && nativeData().workshopSelected()!=null) {
            if(button==0){preview.dragging=true;setFocused(null);return true;}
            if(button==1){preview.reset();return true;}
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) {
        if(button==0 && preview.dragging){preview.rotate(dx,dy);return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseReleased(double x,double y,int button) {
        if (button==0 && preview.dragging){preview.dragging=false;return true;}
        return super.mouseReleased(x,y,button);
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused() && key != 256) {
            if (search.keyPressed(key,scan,mods)) return true;
            if (key != 258) return true;
        }
        return super.keyPressed(key,scan,mods);
    }

    private Action action(int x,int y,int w,int h,Component text,Runnable run) {
        return addRenderableWidget(new Action(x,y,w,h,text,run));
    }
    private String clipped(String value,int width) {
        return font.width(value) <= width ? value : font.plainSubstrByWidth(value, Math.max(0,width-font.width("…"))) + "…";
    }
    private void text(GuiGraphics g, Component value,int x,int y,int color,int width) {
        g.drawString(font,clipped(value.getString(),width),x,y,color,false);
    }

    @Override public void render(GuiGraphics g,int mx,int my,float tick) {
        g.fill(0,0,width,height,0x8C070D11);
        BenchFinish.housing(g,left,top,right,bottom);
        if(wide){
            g.fillGradient(left+1,top+23,listLeft-1,bottom-1,0xFF263A32,0xFF1D2824);
            text(g,label("categoryHeader"),left+8,top+31,MUTED,listLeft-left-16);
            int used=Math.min(categoryButtons.size(),categories.size()+1);
            BenchFinish.vignette(g,menu.getBlockId(),left,listLeft,top+46+19*used,bottom-(railNext.visible?23:8));
        }
        g.fill(listLeft+1,top+23,split-1,bottom-1,PANEL);
        g.fillGradient(split,top+23,right-1,bottom-1,0xFF354138,0xFF25312B);
        text(g,tableName,left+34,top+7,0xFF1D251E,right-left-212);
        if (listSize()==0) text(g,label("empty"),listLeft+9,listY+6,MUTED,split-listLeft-16);
        int pages = (listSize()+rows-1)/rows;
        String page = (pages==0 ? "0" : String.valueOf(1+listOffset()/rows)) + " / " + pages;
        g.drawCenteredString(font,page,(listLeft+split)/2,bottom-15,MUTED);
        var selected=nativeData().workshopSelected();
        ItemStack hovered=ItemStack.EMPTY;
        int hoveredNameWidth = 0;
        if (selected != null) {
            ItemStack output=selected.value().getOutput();
            int x=split+9;
            int nameWidth=(thumbnail ? preview.x-3 : right-13)-x;
            int nameY = top + (thumbnail ? 25 : 30);
            text(g,Component.literal(ChatFormatting.stripFormatting(output.getHoverName().getString())),x,nameY,WHITE,nameWidth);
            text(g,label("yield",output.getCount()),x,nameY+(thumbnail?10:14),GOLD,nameWidth);
            if(mx>=x && mx<x+nameWidth && my>=nameY-1 && my<nameY+9) {
                hovered=output;
                hoveredNameWidth=nameWidth;
            }
            preview.draw(g,output);
            var inputs=selected.value().getInputs();
            BenchFinish.partsSheet(g,x-4,detailY-18,right-5,bottom-46,detailY);
            int headerEnd = right - 9;
            Component amountsLabel = label("amounts");
            int amountsX = headerEnd - font.width(amountsLabel);
            text(g,label("materials"),x,detailY-13,0xFF474838,amountsX-x-3);
            g.drawString(font,amountsLabel,amountsX,detailY-13,0xFF474838,false);
            int missing=0;
            int cellWidth=(int)((right-9-x)/(materialColumns*materialScale));
            g.pose().pushPose();
            g.pose().translate(x,detailY,0);
            g.pose().scale(materialScale,materialScale,1);
            for(int i=0;i<inputs.size();i++) {
                var part=inputs.get(i);
                int have=owned(i), need=part.getCount();
                if (have<need) missing++;
                int cellX=(i%materialColumns)*cellWidth;
                int y=(i/materialColumns)*16;
                ItemStack[] options=part.getIngredient().getItems();
                ItemStack shown=options.length==0?ItemStack.EMPTY:options[(int)((System.currentTimeMillis()/1600)%options.length)];
                g.renderItem(shown,cellX,y);
                String quantity=have+(materialColumns==1?" / ":"/")+need;
                int quantityX=cellX+cellWidth-font.width(quantity)-1;
                int materialNameWidth=quantityX-cellX-20;
                if (materialNameWidth>=font.width("…")) text(g,shown.getHoverName(),cellX+18,y+4,0xFF282E29,materialNameWidth);
                g.drawString(font,quantity,quantityX,y+4,have>=need?0xFF275536:0xFF812E22,false);
                float gridX=(mx-x)/materialScale, gridY=(my-detailY)/materialScale;
                if(gridX>=cellX && gridX<cellX+cellWidth && gridY>=y && gridY<y+16) {
                    hovered=shown;
                    hoveredNameWidth=materialNameWidth;
                }
            }
            g.pose().popPose();
            boolean creative=minecraft.player!=null && minecraft.player.isCreative();
            var status=creative?label("creative"):missing==0?label("ready"):label("missing",missing);
            text(g,status,x,bottom-40,creative||missing==0?GREEN:RED,right-x-12);
        }
        for (var widget:renderables) widget.render(g,mx,my,tick);
        for (Action row:rowButtons) if (row.visible && row.entry!=null && row.isMouseOver(mx,my)) {
            hovered=row.icon;
            hoveredNameWidth=row.nameWidth();
        }
        if (!hovered.isEmpty()) {
            if (hasShiftDown()) g.renderTooltip(font,hovered,mx,my);
            else if (font.width(hovered.getHoverName())>hoveredNameWidth)
                g.renderTooltip(font,hovered.getHoverName(),mx,my);
        }
        else if(wide && mx>=left && mx<listLeft){
            for (Action b:categoryButtons) if(b.visible && b.isMouseOver(mx,my) && font.width(b.getMessage())>b.getWidth()-29)
                g.renderTooltip(font,b.getMessage(),mx,my);
        }
        else if (selected!=null && !thumbnail && preview.contains(mx,my) && !preview.dragging) {
            text(g,label("rotate"),preview.x+6,preview.y+preview.h-13,MUTED,preview.w-12);
        }
    }

    private final class Action extends Button {
        boolean recipeRow,primary,highlight;
        Entry entry;
        ItemStack icon = ItemStack.EMPTY;
        private boolean highlighted() {
            return highlight || (entry!=null && nativeData().workshopSelected()==entry.recipe);
        }
        private int nameWidth() { return getWidth()-(highlighted()?33:29); }
        Action(int x,int y,int w,int h,Component msg,Runnable run) {
            super(x,y,w,h,msg,b -> run.run(),DEFAULT_NARRATION);
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt) {
            boolean selected=highlighted();
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            int background=selected?0xFF605940:isHoveredOrFocused()&&active?0xFF43564A:SURFACE;
            if (primary && active) BenchFinish.actionPlate(g,x,y,w,h,isHoveredOrFocused());
            else {
                g.fill(x,y,x+w,y+h,background);
                g.fill(x,y,x+w,y+1,selected?0xFFAA9368:0xFF47564A);
                g.fill(x,y+h-1,x+w,y+h,0xFF202B25);
            }
            if (isFocused()) g.renderOutline(x,y,w,h,WHITE);
            if (selected) {
                g.fill(x,y,x+2,y+h,GOLD);
                g.fill(x+w-6,y+h/2-1,x+w-3,y+h/2+2,GOLD);
            }
            int color=active?(primary?INK:WHITE):MUTED;
            if(recipeRow) {
                g.renderItem(icon,x+5,y+1);
                text(g,getMessage(),x+25,y+(h-8)/2,color,nameWidth());
            } else {
                String msg=clipped(getMessage().getString(),w-4);
                g.drawString(font,msg,x+(w-font.width(msg))/2,y+(h-8)/2,color,false);
            }
        }
    }
}
