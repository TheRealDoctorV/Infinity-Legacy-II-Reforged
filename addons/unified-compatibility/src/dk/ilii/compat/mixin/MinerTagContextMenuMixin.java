package dk.ilii.compat.mixin;

import com.appliedenhancements.client.menu.NetworkItemContextMenu;
import dk.ilii.compat.client.MinerTagMenu;
import java.util.List;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets="com.appliedenhancements.integration.jei.JeiItemContextMenuHandler", remap=false)
public abstract class MinerTagContextMenuMixin {
    @Redirect(method="openCaptured", at=@At(value="INVOKE", target="Lcom/appliedenhancements/client/menu/NetworkItemContextMenu;openActions(IIIILjava/util/List;)V"))
    private void ilii$minerTags(NetworkItemContextMenu menu, int x, int y, int width, int height,
                                List<NetworkItemContextMenu.ActionEntry> entries,
                                Screen screen, double mouseX, double mouseY, ITypedIngredient<?> typed) {
        menu.openActions(x, y, width, height,
            MinerTagMenu.append(menu, x, y, width, height, entries, typed.getItemStack().orElse(ItemStack.EMPTY)));
    }
}
