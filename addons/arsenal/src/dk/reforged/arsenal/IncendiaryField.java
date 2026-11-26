package dk.reforged.arsenal;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import ua.zentix.incoming.warhead.Warheads;
/** Bounded follow-up fire patches using Incoming's fire config and terrain checks. */
@EventBusSubscriber(modid=Arsenal.ID)
public final class IncendiaryField {
    private static final Map<ServerLevel,Deque<Vec3>> PATCHES=new IdentityHashMap<>();
    public static void queue(ServerLevel level,Vec3 center){
        var q=PATCHES.computeIfAbsent(level,k->new ArrayDeque<>());
        for(int i=0;i<80&&q.size()<2400;i++){double a=i*2.3999632297,r=20*Math.sqrt((i+.5)/80);q.add(center.add(Math.cos(a)*r,0,Math.sin(a)*r));}
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel level))return;var q=PATCHES.get(level);if(q==null)return;
        for(int i=0;i<8&&!q.isEmpty();i++){var p=q.removeFirst();Warheads.igniteGround(level,p.x,p.z);}if(q.isEmpty())PATCHES.remove(level);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){PATCHES.clear();}
}
