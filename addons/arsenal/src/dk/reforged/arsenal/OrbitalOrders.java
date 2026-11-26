package dk.reforged.arsenal;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ua.zentix.incoming.strike.ServerActions;
/** Route through native permissions, targeting, inventory payment, limits and cancellation. */
public final class OrbitalOrders {
    public static void receive(OrbitalPacket packet,IPayloadContext context){
        if(!(context.player() instanceof ServerPlayer p)||!MissileSpecs.odin(packet.order().loadout().weapon())||packet.order().loadout().nuclear())return;
        if(!ServerActions.mayUse(p))return;
        if(packet.order().from().isPresent()||!packet.order().via().isEmpty()){
            p.displayClientMessage(Component.literal("Odin uses an orbital approach. Clear ground routes and launch sites first."),true);return;
        }
        for(var hand:net.minecraft.world.InteractionHand.values()){
            var item=p.getItemInHand(hand);
            if(item.getItem() instanceof ua.zentix.incoming.item.DesignatorItem&&!ua.zentix.incoming.launcher.LauncherLinks.of(item).isEmpty()){
                p.displayClientMessage(Component.literal("Unlink ground launchers before requesting Odin."),true);return;
            }
        }
        var previous=OrbitalOptions.CONTEXT.get();
        try{OrbitalOptions.CONTEXT.set(packet.options());ServerActions.fire(packet.order(),context);}
        finally{OrbitalOptions.CONTEXT.set(previous);}
    }
}
