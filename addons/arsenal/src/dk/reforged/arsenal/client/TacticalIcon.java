package dk.reforged.arsenal.client;
import dk.reforged.arsenal.Arsenal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
public final class TacticalIcon {
    public static final ResourceLocation TEXTURE=Arsenal.id("textures/gui/tactical_nuke.png");
    private TacticalIcon(){}
    public static void draw(GuiGraphics g,int x,int y,int size){g.blit(TEXTURE,x,y,size,size,0,0,64,64,64,64);}
}
