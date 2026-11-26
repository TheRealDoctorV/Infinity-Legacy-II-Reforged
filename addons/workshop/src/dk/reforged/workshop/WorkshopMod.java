package dk.reforged.workshop;

import com.tacz.guns.client.gui.GunSmithTableScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "reforged_workshop", dist = Dist.CLIENT)
public final class WorkshopMod {
    public WorkshopMod() {
        NeoForge.EVENT_BUS.addListener(this::openWorkbench);
    }

    private void openWorkbench(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof GunSmithTableScreen original
                && original.getClass() == GunSmithTableScreen.class) {
            var player = Minecraft.getInstance().player;
            if (player != null) event.setNewScreen(new WorkshopScreen(original.getMenu(), player.getInventory(), original.getTitle()));
        }
    }
}
