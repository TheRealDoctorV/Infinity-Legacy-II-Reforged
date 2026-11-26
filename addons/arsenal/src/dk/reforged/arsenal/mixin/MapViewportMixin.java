package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.MilitaryUi;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.screen.MapScreen;
@Mixin(value=MapScreen.class,remap=false)
public abstract class MapViewportMixin {
    @Redirect(method="renderBackground",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;enableScissor(IIII)V"))
    private void scissor(GuiGraphics g,int x,int y,int r,int b){MilitaryUi.scissor(g,x,y,r,b);}
    @ModifyConstant(method="renderBackground",constant=@Constant(intValue=1208620048)) private int tint(int old){return 0x1810140c;}
    @ModifyConstant(method="renderBackground",constant=@Constant(intValue=811663248)) private int grid(int old){return 0x385f7050;}
    @ModifyConstant(method="renderBackground",constant=@Constant(intValue=-53200)) private int target(int old){return 0xffd2b477;}
    @ModifyConstant(method="crosshair",constant=@Constant(intValue=-53200)) private static int crosshair(int old){return 0xffd2b477;}
    @ModifyConstant(method="renderBackground",constant=@Constant(intValue=-251703232)) private int spread(int old){return 0xffd2b477;}
    @ModifyConstant(method="renderBackground",constant=@Constant(intValue=956248096)) private int spreadFill(int old){return 0x20d2b477;}
}
