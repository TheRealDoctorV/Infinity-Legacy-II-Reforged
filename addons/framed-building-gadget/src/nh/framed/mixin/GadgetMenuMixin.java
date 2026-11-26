package nh.framed.mixin;

import com.direwolf20.buildinggadgets2.client.screen.ModeRadialMenu;
import com.direwolf20.buildinggadgets2.common.items.BaseGadget;
import com.direwolf20.buildinggadgets2.common.items.GadgetBuilding;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import nh.framed.GadgetMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModeRadialMenu.class)
abstract class GadgetMenuMixin extends Screen {
    protected GadgetMenuMixin(Component title) { super(title); }

    @Inject(method="init", at=@At(value="INVOKE",
            target="Lcom/direwolf20/buildinggadgets2/client/screen/ModeRadialMenu;updateButtons()V"))
    private void addFramedDataIcon(CallbackInfo ci) {
        if (BaseGadget.getGadget(minecraft.player).getItem() instanceof GadgetBuilding) {
            addRenderableWidget(GadgetMenu.createIcon());
        }
    }
}
