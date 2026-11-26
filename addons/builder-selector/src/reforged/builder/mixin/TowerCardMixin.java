package reforged.builder.mixin;

import igentuman.mbtool.client.gui.MultiblockButton;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MultiblockButton.class, remap = false)
abstract class TowerCardMixin extends AbstractButton {
    @Unique private static final String PREFIX = "mbtool.structure.morethermalevaporation_";
    @Shadow public abstract MultiblockStructure getStructure();

    protected TowerCardMixin(int x, int y, int width, int height, Component label) {
        super(x, y, width, height, label);
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void reforged$labelTower(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        var shape = getStructure();
        if (shape == null) return;
        String name = shape.getName();
        if (name == null || !name.startsWith(PREFIX)) return;
        int end = name.indexOf("_evaporation_", PREFIX.length());
        if (end <= PREFIX.length()) return;
        String tier = Character.toUpperCase(name.charAt(PREFIX.length())) + name.substring(PREFIX.length() + 1, end);
        String size = shape.getWidth() + "×" + shape.getHeight() + "×" + shape.getDepth();
        var font = Minecraft.getInstance().font;
        int center = getX() + getWidth() / 2;
        graphics.drawCenteredString(font, tier, center, getY() + 3, 0xFFFFFFFF);
        graphics.drawCenteredString(font, size, center, getBottom() - font.lineHeight - 2, 0xFFFFFFFF);
    }
}
