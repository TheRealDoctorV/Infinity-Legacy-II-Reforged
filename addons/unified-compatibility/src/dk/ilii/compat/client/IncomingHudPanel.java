package dk.ilii.compat.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Draw just Incoming's flight list after JourneyMap, leaving its world markers alone. */
@EventBusSubscriber(modid = "ilii_compat", value = Dist.CLIENT)
public final class IncomingHudPanel {
    private record Line(Component text, int color) {}
    private record WrappedLine(FormattedCharSequence text, int color) {}
    private static final List<Line> lines = new ArrayList<>();
    private IncomingHudPanel() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void beginFrame(RenderGuiEvent.Pre event) { lines.clear(); }

    public static int capture(Font font, Component text, int x, int color) {
        Component readable = TextColor.fromLegacyFormat(ChatFormatting.DARK_GRAY).equals(text.getStyle().getColor())
            ? text.copy().withStyle(ChatFormatting.GRAY) : text.copy();
        lines.add(new Line(readable, color));
        return x + font.width(text);
    }

    // JourneyMap's Last mode uses RenderGuiEvent.Post at NORMAL priority.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void finishFrame(RenderGuiEvent.Post event) {
        if (lines.isEmpty()) return;
        List<Line> frame = List.copyOf(lines);
        lines.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.level == null || mc.player == null) return;
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        int maxWidth = Math.max(40, Math.min(g.guiWidth() - 16, Math.max(170, g.guiWidth() / 2)));
        List<WrappedLine> wrapped = new ArrayList<>();
        for (Line line : frame) for (FormattedCharSequence text : font.split(line.text(), maxWidth))
            wrapped.add(new WrappedLine(text, line.color()));
        if (wrapped.isEmpty()) return;
        int width = wrapped.stream().mapToInt(l -> font.width(l.text())).max().orElse(0);
        int right = g.guiWidth() - 6, left = right - width, top = 6;
        int bottom = top + wrapped.size() * (font.lineHeight + 2);
        g.flush();
        g.pose().pushPose();
        try {
            // Explicit foreground depth also clears depth left by other HUD renderers.
            g.pose().translate(0, 0, 1000);
            g.fill(left - 4, top - 4, right + 4, bottom + 2, 0xE80C1018);
            g.fill(left - 4, top - 4, right + 4, top - 3, 0xFFC46E74);
            int y = top;
            for (WrappedLine line : wrapped) {
                g.drawString(font, line.text(), right - font.width(line.text()), y, line.color(), true);
                y += font.lineHeight + 2;
            }
            g.flush();
        } finally { g.pose().popPose(); }
    }
}
