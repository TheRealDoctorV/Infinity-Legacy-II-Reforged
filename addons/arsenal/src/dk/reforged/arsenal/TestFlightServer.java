package dk.reforged.arsenal;
import java.util.*;
import dk.reforged.arsenal.mixin.ServerActionsAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ua.zentix.incoming.strike.ServerActions;
import ua.zentix.incoming.launcher.LauncherLinks;
import ua.zentix.incoming.item.DesignatorItem;
import ua.zentix.incoming.net.C2S;

@EventBusSubscriber(modid=Arsenal.ID)
public final class TestFlightServer {
    private record Pending(UUID owner,ResourceKey<Level> dimension,C2S.Fire order,ServerActions.Aim aim,FlightOptions options,int due){}
    private static final Map<UUID,Pending> PENDING=new HashMap<>();
    public static boolean permitted(ServerPlayer p){return p.isCreative()||p.hasPermissions(2);}
    public static void receive(TestFlightPacket packet,IPayloadContext ctx){
        if(!(ctx.player() instanceof ServerPlayer p))return;
        if(!permitted(p)||!ServerActions.mayUse(p)||(!MissileSpecs.ours(packet.order().loadout().weapon())||MissileSpecs.odin(packet.order().loadout().weapon()))||packet.order().loadout().nuclear())return;
        for(var hand:net.minecraft.world.InteractionHand.values()){
            var stack=p.getItemInHand(hand);
            if(stack.getItem() instanceof DesignatorItem&&!LauncherLinks.of(stack).isEmpty()){
                p.displayClientMessage(Component.literal("Unlink fixed launchers to use creative flight settings."),true);return;
            }
        }
        if(PENDING.containsKey(p.getUUID())){p.displayClientMessage(Component.literal("A test launch is already counting down. Abort it first."),true);return;}
        var aim=ServerActionsAccess.arsenal$aim(p,packet.order());if(aim==null)return;
        var plan=packet.options();if(!plan.enabled())plan=new FlightOptions(false,100,100,0,0,0,0,plan.bunkerDepth());var pending=new Pending(p.getUUID(),p.level().dimension(),packet.order(),aim,plan,p.server.getTickCount()+plan.delay()*20);
        if(plan.delay()==0)execute(p,pending);else {
            PENDING.put(p.getUUID(),pending);
            p.displayClientMessage(Component.literal("Launch in "+plan.delay()+" s - open console to abort"),true);
        }
    }
    private static void execute(ServerPlayer p,Pending pending){
        if(!permitted(p)||!p.level().dimension().equals(pending.dimension()))return;
        FlightOptions previous=FlightOptions.CONTEXT.get();
        try{FlightOptions.CONTEXT.set(pending.options());ServerActionsAccess.arsenal$fire(p,pending.order(),pending.aim());}
        finally{FlightOptions.CONTEXT.set(previous);}
    }
    public static void cancel(UUID player){
        if(PENDING.remove(player)==null)return;
        var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        var p=server==null?null:server.getPlayerList().getPlayer(player);
        if(p!=null)p.displayClientMessage(Component.literal("Launch countdown cancelled."),true);
    }
    public static void cancelAll(){for(var owner:List.copyOf(PENDING.keySet()))cancel(owner);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var server=e.getServer();var ready=new ArrayList<Pending>();
        var it=PENDING.values().iterator();
        while(it.hasNext()){
            var next=it.next();var p=server.getPlayerList().getPlayer(next.owner());
            if(p==null||!permitted(p)||!p.level().dimension().equals(next.dimension())){it.remove();continue;}
            int remain=next.due()-server.getTickCount();
            if(remain<=0){ready.add(next);it.remove();}
            else if(remain%20==0)p.displayClientMessage(Component.literal("Launch in "+remain/20+" s - open console to abort"),true);
        }
        for(var p:ready){var player=server.getPlayerList().getPlayer(p.owner());if(player!=null)execute(player,p);}
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent e){PENDING.clear();FlightOptions.CONTEXT.remove();}
}
