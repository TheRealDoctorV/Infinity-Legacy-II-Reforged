package nh.framed;

import com.direwolf20.buildinggadgets2.client.screen.ModeRadialMenu;
import com.direwolf20.buildinggadgets2.client.screen.widgets.GuiIconActionable;
import com.direwolf20.buildinggadgets2.common.items.BaseGadget;
import com.direwolf20.buildinggadgets2.common.items.GadgetBuilding;
import java.lang.reflect.Constructor;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class GadgetMenu {
    private GadgetMenu() {}

    // BG2 lays out and fades only its private PositionedIconActionable subclass.
    private static final Constructor<? extends GuiIconActionable> ICON = findIconConstructor();

    private static Constructor<? extends GuiIconActionable> findIconConstructor() {
        try {
            var type = Class.forName(ModeRadialMenu.class.getName() + "$PositionedIconActionable")
                    .asSubclass(GuiIconActionable.class);
            var constructor = type.getDeclaredConstructor(Component.class, String.class,
                    ModeRadialMenu.ScreenPosition.class, boolean.class, Predicate.class);
            constructor.setAccessible(true);
            return constructor;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot access the Building Gadgets radial icon", exception);
        }
    }

    public static GuiIconActionable createIcon() {
        try {
            return ICON.newInstance(Component.translatable("framedbuilding.setting"), "reforged_framed_data",
                    ModeRadialMenu.ScreenPosition.RIGHT, true, (Predicate<Boolean>) GadgetMenu::toggle);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot create the framed data menu icon", exception);
        }
    }

    private static boolean toggle(boolean clicked) {
        var gadget = BaseGadget.getGadget(Minecraft.getInstance().player);
        if (!(gadget.getItem() instanceof GadgetBuilding)) return false;
        boolean enabled = FramedBuilding.enabled(gadget);
        if (clicked) {
            enabled = !enabled;
            gadget.set(FramedBuilding.ENABLED, enabled);
            PacketDistributor.sendToServer(new FramedBuilding.Setting(enabled));
        }
        return enabled;
    }
}
