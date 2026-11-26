package dk.reforged.powahars;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(PackFix.ID)
public final class PackFix {
    public static final String ID = "reforged_powah_ars";

    public PackFix(IEventBus bus) {
        bus.addListener(PackFix::addPack);
    }

    private static void addPack(AddPackFindersEvent event) {
        event.addPackFinders(ResourceLocation.fromNamespaceAndPath(ID, "without_reactive"),
                PackType.SERVER_DATA, Component.literal("Reforged: remove Reactive"),
                PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
