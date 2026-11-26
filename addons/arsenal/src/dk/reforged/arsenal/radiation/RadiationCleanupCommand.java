package dk.reforged.arsenal.radiation;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import dk.reforged.arsenal.Arsenal;
import net.minecraft.commands.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import ua.zentix.incoming.nuclear.radiation.RadiationTicker;

@EventBusSubscriber(modid=Arsenal.ID)
public final class RadiationCleanupCommand {
    private RadiationCleanupCommand(){}
    @SubscribeEvent public static void register(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("incoming").then(Commands.literal("clearradiation")
            .requires(s->s.hasPermission(2)).executes(c->clean(c.getSource(),256))
            .then(Commands.argument("radius",IntegerArgumentType.integer(1,RadiationCleanupData.MAX_RADIUS))
                .executes(c->clean(c.getSource(),IntegerArgumentType.getInteger(c,"radius"))))));
    }
    private static int clean(CommandSourceStack source,int radius){
        var level=source.getLevel();var center=source.getPosition();
        RadiationCleanupData.get(level).clean(level,center.x,center.z,radius);
        int treated=0;
        for(var player:level.players())if(Math.hypot(player.getX()-center.x,player.getZ()-center.z)<=radius){
            RadiationTicker.clear(player);
            player.removeEffect(MobEffects.CONFUSION);
            RadiationTicker.sync(player);
            treated++;
        }
        int count=treated;
        source.sendSuccess(()->Component.literal("Cleared existing Incoming radiation within "+radius+
            " blocks (horizontal radius); treated "+count+" player(s). New detonations can contaminate this area again."),true);
        return Math.max(1,treated);
    }
}
