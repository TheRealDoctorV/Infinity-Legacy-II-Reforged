package dk.reforged.arsenal.client;

import java.util.List;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dk.reforged.arsenal.Arsenal;
import dk.reforged.arsenal.ArsenalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import ua.zentix.incoming.client.nuclear.ClientNuclear;

/** Presentation clock only. Never removes native detonations or changes their physical clock. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class NuclearSmokeFade {
    private NuclearSmokeFade() {}
    public static double opacity(double ticks) {return opacity(ticks,ArsenalConfig.nuclearSmokeTicks());}
    public static double opacity(double ticks,double lifetime) {
        if(lifetime<=0)return 0;
        double fade=Math.min(200,lifetime);
        double t=Math.clamp((ticks-lifetime+fade)/fade,0,1);
        double remaining=1-t*t*(3-2*t);
        return remaining*remaining;
    }
    public static double opacity(ClientNuclear.Active a,float partial) {
        return NuclearSmokeControl.hidden(a.d)?0:opacity(a.ticks(partial));
    }
    /** Only pass this list to smoke rendering, never map markers, sounds or radiation. */
    public static List<ClientNuclear.Active> visible(List<ClientNuclear.Active> all) {
        return all.stream().filter(a->opacity(a,0)>0).toList();
    }
    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        for(String root:List.of("incoming","reforged"))
            event.getDispatcher().register(Commands.literal(root).then(Commands.literal("nuclearsmoke")
                .executes(c->report()).then(Commands.argument("seconds",IntegerArgumentType.integer(0,600))
                    .executes(c->{ArsenalConfig.NUCLEAR_SMOKE_SECONDS.set(IntegerArgumentType.getInteger(c,"seconds"));
                        ArsenalConfig.CLIENT_SPEC.save();return report();}))));
    }
    private static int report() {
        var player=Minecraft.getInstance().player;
        if(player!=null)player.displayClientMessage(Component.literal("Nuclear smoke: "+ArsenalConfig.nuclearSmokeTicks()/20+
            " seconds after impact. Local visuals; radiation and damage unchanged."),false);
        return 1;
    }
}
