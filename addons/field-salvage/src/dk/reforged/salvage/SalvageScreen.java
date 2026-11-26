package dk.reforged.salvage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;


@EventBusSubscriber(modid=SalvageMod.ID, value=Dist.CLIENT)
public final class SalvageScreen extends AbstractContainerScreen<SalvageMenu> {
    @SubscribeEvent public static void register(RegisterMenuScreensEvent event) {
        event.register(SalvageMod.MENU.get(), SalvageScreen::new);
    }
    private Button salvage;

    public SalvageScreen(SalvageMenu menu, Inventory inventory, Component title) {
        super(menu,inventory,title);
        imageWidth=182;
        imageHeight=200;
        inventoryLabelX=10;
        inventoryLabelY=105;
    }
    @Override protected void init() {
        super.init();
        salvage=addRenderableWidget(Button.builder(Component.translatable("field_salvage.confirm"), b ->
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0))
            .bounds(leftPos+106,topPos+79,66,18).build());
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy) {
        if (dy!=0 && menu.totalRows.get()>SalvageMenu.VISIBLE_ROWS &&
                x>=leftPos+43 && x<leftPos+170 && y>=topPos+33 && y<topPos+69) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,dy>0?1:2);
            return true;
        }
        return super.mouseScrolled(x,y,dx,dy);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt) {
        salvage.active=menu.available.get()!=0;
        super.render(g,mx,my,dt);
        renderTooltip(g,mx,my);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,title,10,7,0x30291E,false);
        g.drawString(font,Component.translatable("field_salvage.returns"),43,23,0xEBDFC5,false);
        if (menu.totalRows.get()>SalvageMenu.VISIBLE_ROWS) {
            String range=(menu.firstRow.get()+1)+"–"+(menu.firstRow.get()+SalvageMenu.VISIBLE_ROWS)+"/"+menu.totalRows.get();
            g.drawString(font,range,169-font.width(range),23,0xD6CBB6,false);
        }
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xD6CBB6,false);
        var input=menu.getSlot(0).getItem();
        String hint=input.isEmpty()?"input":menu.available.get()==0?"no_recipe":
                input.getItem() instanceof com.tacz.guns.api.item.IGun?"ammo":"fractions";
        g.drawWordWrap(font,Component.translatable("field_salvage."+hint),10,76,93,0xE5D8BC);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my) {
        int x=leftPos,y=topPos;
        g.fill(x-2,y-2,x+imageWidth+2,y+imageHeight+2,0xFF202621);
        g.fillGradient(x,y,x+imageWidth,y+imageHeight,0xFF3C5145,0xFF25342F);
        g.fillGradient(x+1,y+1,x+imageWidth-1,y+18,0xFFD3BA87,0xFFAE9168);
        g.fill(x+7,y+72,x+175,y+73,0xFF799082);
        for(var slot: menu.slots) {
            g.fill(x+slot.x-1,y+slot.y-1,x+slot.x+17,y+slot.y+17,0xFF6F7869);
            g.fill(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFF1B2925);
        }
    }
}
