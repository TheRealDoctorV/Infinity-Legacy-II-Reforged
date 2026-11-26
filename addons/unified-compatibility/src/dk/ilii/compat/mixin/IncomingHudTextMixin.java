package dk.ilii.compat.mixin;

import dk.ilii.compat.client.IncomingHudPanel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "ua.zentix.incoming.client.hud.StrikesHud", remap = false)
public abstract class IncomingHudTextMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"),
        require = 4, expect = 4, allow = 4, remap = false)
    private static int ilii$foregroundFlightText(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        return IncomingHudPanel.capture(font, text, x, color);
    }
}
