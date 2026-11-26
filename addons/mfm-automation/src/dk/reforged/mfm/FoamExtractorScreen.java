package dk.reforged.mfm;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = MfmAutomation.ID, value = Dist.CLIENT)
public final class FoamExtractorScreen extends AbstractContainerScreen<FoamExtractorMenu> {
    @SubscribeEvent public static void register(RegisterMenuScreensEvent event) { event.register(MfmAutomation.EXTRACTOR_MENU.get(), FoamExtractorScreen::new); }
    public FoamExtractorScreen(FoamExtractorMenu menu, Inventory player, Component title) {
        super(menu, player, title);
        imageWidth = 176; imageHeight = 173; inventoryLabelY = 79;
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 7, 0x404040, false);
        graphics.drawString(font, Component.translatable("reforged_mfm.status." + menu.status()), 8, 53, 0x404040, false);
        graphics.drawString(font, Component.translatable("reforged_mfm.overload", menu.overload(), FoamExtractorBlockEntity.OVERLOAD_COST), 8, 65, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        graphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);
        graphics.fill(x + 3, y + imageHeight - 3, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        for (var slot : menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF373737);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 17, y + slot.y + 17, 0xFFFFFFFF);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF8B8B8B);
        }
        int color = menu.status() == FoamExtractorBlockEntity.RUNNING ? 0xFF399EBB : 0xFF8B8B8B;
        graphics.fill(x + 78, y + 37, x + 94, y + 41, color);
        for (int offset = 0; offset < 5; offset++) graphics.fill(x + 91 + offset, y + 33 + offset, x + 92 + offset, y + 45 - offset, color);
    }
}
