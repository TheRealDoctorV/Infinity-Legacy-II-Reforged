package dk.reforged.arsenal.client;

import ua.zentix.incoming.client.fx.plume.Motor;
import dk.reforged.arsenal.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

/** Presentation lifetimes for the native ICBM motor, including Tactical Nuke. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class NuclearLaunchSmoke {
    private NuclearLaunchSmoke() {}
    public static double cloudSeconds(){return ArsenalConfig.launchSmokeSeconds();}
    public static double trailSeconds(){return cloudSeconds()*.6;}
    public static boolean motor(Motor motor) {return motor!=null&&"icbm stage".equals(motor.name());}
    public static double fade(double seconds,double lifetime) {return SmokeControl.opacity(seconds*20,lifetime*20);}
    @SubscribeEvent public static void commands(RegisterClientCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("incoming").then(Commands.literal("launchsmoke").executes(c->report())
            .then(Commands.argument("seconds",IntegerArgumentType.integer(0,120)).executes(c->{
                ArsenalConfig.LAUNCH_SMOKE_SECONDS.set(IntegerArgumentType.getInteger(c,"seconds"));ArsenalConfig.CLIENT_SPEC.save();return report();}))));
    }
    private static int report(){var p=Minecraft.getInstance().player;if(p!=null)p.displayClientMessage(Component.literal(
        "Launch smoke: "+ArsenalConfig.launchSmokeSeconds()+" s. Trail segments: "+trailSeconds()+" s."),false);return 1;}
}
