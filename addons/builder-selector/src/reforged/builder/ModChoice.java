package reforged.builder;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Keep all mod names legible within the two columns of the existing picker. */
public final class ModChoice extends Button {
    public ModChoice(Component label, int x, int y, int width, OnPress press) {
        super(x, y, width, 18, label, press, DEFAULT_NARRATION);
        setTooltip(Tooltip.create(label));
    }
    @Override public void renderString(GuiGraphics g, Font font, int color) {
        int max = getWidth()-6;
        int length = font.width(getMessage());
        if (length <= max) { super.renderString(g, font, color); return; }
        float scale = Math.max(0.70f, (float)max/length);
        var lines = font.split(getMessage(), (int)(max/scale)+1);
        if (lines.size()>2) { super.renderString(g, font, color); return; }
        var pose=g.pose();
        pose.pushPose();
        pose.translate(getX()+getWidth()/2f, getY()+getHeight()/2f, 0);
        pose.scale(scale,scale,1);
        int y=-lines.size()*font.lineHeight/2;
        for (var line : lines) {
            g.drawString(font,line,-font.width(line)/2,y,color);
            y+=font.lineHeight;
        }
        pose.popPose();
    }
}

