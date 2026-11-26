package dk.reforged.workshop;

import net.minecraft.client.gui.screens.Screen;

public final class BenchOverlays {
    private BenchOverlays() {}

    public static boolean hiddenOn(Screen screen) {
        return screen instanceof WorkshopScreen || (screen != null &&
                screen.getClass().getName().equals("dk.reforged.salvage.SalvageScreen"));
    }
}
