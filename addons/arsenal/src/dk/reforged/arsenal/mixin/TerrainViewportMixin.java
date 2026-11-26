package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.MilitaryUi;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.map.TerrainTiles;
@Mixin(value=TerrainTiles.class,remap=false)
public abstract class TerrainViewportMixin {
    @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;enableScissor(IIII)V"))
    private static void scissor(GuiGraphics g,int x,int y,int r,int b){MilitaryUi.scissor(g,x,y,r,b);}
}
