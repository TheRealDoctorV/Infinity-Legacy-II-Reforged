package dk.reforged.arsenal.client;

import java.util.*;
import dk.reforged.arsenal.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import ua.zentix.incoming.IncomingConfig;
import ua.zentix.incoming.client.hud.ClientFlights;
import ua.zentix.incoming.client.cam.ProjectileCamera;

/** Owner-only, server-confirmed mission state. Never infers a target from a moving rod. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class OrbitalClient {
    public static OrbitalOptions options=OrbitalOptions.DEFAULT;
    static final State STATE=new State();
    static final class Mission {
        OrbitalStatus status;long received;int number,phaseDuration;
        Mission(OrbitalStatus status,long received){this.status=status;this.received=received;phaseDuration=Math.max(1,status.ticksLeft());}
        double progress(double now){return Math.clamp(1-(status.ticksLeft()-Math.max(0,now-received))/(double)phaseDuration,0,1);}
        int seconds(int ticks,long now){return (int)Math.max(0,((long)ticks-Math.max(0,now-received)+19)/20);}
        int phaseSeconds(long now){return seconds(status.ticksLeft(),now);}
        int totalSeconds(long now){return seconds(status.totalLeft(),now);}
        String number(){return number==0?"":" #"+number;}
    }
    static final class State {
        Object world;final LinkedHashMap<UUID,Mission> missions=new LinkedHashMap<>();
        void clean(Object current,long now){
            if(current==null||world!=current){missions.clear();world=current;return;}
            missions.values().removeIf(m->now<m.received||now-m.received>(m.status.phase()<3?100:60));
        }
        void receive(Object current,long now,OrbitalStatus next){
            clean(current,now);
            if(current==null||next.phase()<0||next.phase()>4||next.ticksLeft()<0||next.totalLeft()<0
                ||!finite(next.target())||!finite(next.satellitePosition()))return;
            var old=missions.get(next.mission());
            if(old!=null&&next.phase()<old.status.phase())return;
            if(old==null){
                if(missions.size()>=32)missions.remove(missions.keySet().iterator().next());
                missions.put(next.mission(),new Mission(next,now));
            }else{if(old.status.phase()!=next.phase())old.phaseDuration=Math.max(1,next.ticksLeft());old.status=next;old.received=now;}
        }
        Mission primary(){
            Mission latest=null,active=null;
            for(var m:missions.values()){latest=m;if(m.status.phase()<3)active=m;}
            return active!=null?active:latest;
        }
    }
    private static boolean finite(Vec3 v){return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
    static long now(){var mc=Minecraft.getInstance();return mc.level==null?0:mc.level.getGameTime();}
    static void refresh(){
        var mc=Minecraft.getInstance();STATE.clean(mc.level,now());
        for(var m:STATE.missions.values()){var f=ClientFlights.find(m.status.mission());if(f!=null)m.number=f.number;}
    }
    public static void receive(OrbitalStatus next){var mc=Minecraft.getInstance();STATE.receive(mc.level,now(),next);}
    public static String phase(){
        refresh();var m=STATE.primary();if(m==null)return "Awaiting orbital order";
        String label=switch(m.status.phase()){
            case 0->"SATELLITE POSITIONING";case 1->"TARGET LOCKED / RELEASE";
            case 2->"ROD DESCENDING";case 3->"IMPACT CONFIRMED";default->"MISSION ABORTED";};
        return m.status.phase()<3?label+"  "+m.phaseSeconds(now())+"s":label;
    }
    /** A copy for drawing only: tracking, camera, alerts and other owners are untouched. */
    public static List<ClientFlights.Tracked> nativeFlights(List<ClientFlights.Tracked> flights){
        refresh();if(STATE.missions.isEmpty())return flights;
        return flights.stream().filter(f->!f.weapon().getSerializedName().equals("reforged_odin")
            ||!STATE.missions.containsKey(f.id)).toList();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){refresh();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();refresh();var selected=STATE.primary();
        if(selected==null||mc.player==null||mc.options.hideGui||mc.screen!=null||!IncomingConfig.CLIENT.hud.get())return;
        var g=e.getGuiGraphics();g.flush();g.pose().pushPose();
        try{
            // The existing foreground flight-warning panel uses z=1000.
            // World markers stay below it; only our separate telemetry card is higher.
            g.pose().translate(0,0,900);
            if(!ProjectileCamera.isActive())OrbitalHud.markers(g,STATE.missions.values(),e.getPartialTick().getGameTimeDeltaPartialTick(false));
            g.flush();g.pose().translate(0,0,250);
            OrbitalHud.panel(g,selected,STATE.missions.values(),now());g.flush();
        }finally{g.pose().popPose();}
    }
}
