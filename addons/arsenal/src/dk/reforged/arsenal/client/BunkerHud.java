package dk.reforged.arsenal.client;

import java.util.*;
import dk.reforged.arsenal.*;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import ua.zentix.incoming.IncomingConfig;
import ua.zentix.incoming.client.hud.ClientFlights;

/** Compact, bounded telemetry with no client-side invented penetration progress. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class BunkerHud {
    static final LinkedHashMap<UUID,Reading> READINGS=new LinkedHashMap<>();
    private static Object world;
    record Reading(BunkerStatus status,long received,int number){}
    static long now(){var level=Minecraft.getInstance().level;return level==null?0:level.getGameTime();}
    static void clean(){
        Object current=Minecraft.getInstance().level;
        if(world!=current){READINGS.clear();world=current;}
        long now=now();READINGS.values().removeIf(r->now<r.received||now-r.received>(r.status.phase()==0?100:140));
    }
    public static void receive(BunkerStatus s){
        clean();if(world==null||!Double.isFinite(s.depth())||s.depth()<0||s.depth()>160||s.phase()<0||s.phase()>2||s.selectedDepth()<0||s.selectedDepth()>FlightOptions.MAX_DEPTH)return;
        var old=READINGS.get(s.missile());
        if(old!=null&&(old.status.phase()>0&&s.phase()==0||s.depth()+.001<old.status.depth()))return;
        var flight=ClientFlights.find(s.missile());int number=flight!=null?flight.number:old==null?0:old.number;
        if(READINGS.size()>=32&&!READINGS.containsKey(s.missile()))READINGS.remove(READINGS.keySet().iterator().next());
        READINGS.put(s.missile(),new Reading(s,now(),number));
    }
    public static String depthText(BunkerStatus s){
        String depth=String.format(Locale.ROOT,"%.1f",s.depth());
        return s.selectedDepth()==0?depth+" blocks / AUTO":depth+" / "+s.selectedDepth()+" blocks";
    }
    public static BunkerStatus latest(){clean();Reading selected=primary();return selected==null?null:selected.status;}
    private static Reading primary(){Reading latest=null,active=null;for(var r:READINGS.values()){latest=r;if(r.status.phase()==0)active=r;}return active==null?latest:active;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){clean();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderGuiEvent.Post e){
        clean();var mc=Minecraft.getInstance();var r=primary();
        if(r==null||mc.player==null||mc.options.hideGui||mc.screen!=null||!IncomingConfig.CLIENT.hud.get())return;
        var g=e.getGuiGraphics();int x=8,y=OrbitalClient.STATE.primary()==null?24:108;
        int w=Math.min(206,Math.max(150,g.guiWidth()/2-16));
        g.flush();g.pose().pushPose();g.pose().translate(0,0,1150);
        try{
            g.fill(x,y,x+w,y+48,0xee151b16);g.renderOutline(x,y,w,48,0xff59604b);g.fill(x,y,x+2,y+48,0xffd2b477);
            String phase=switch(r.status.phase()){case 0->"PENETRATING";case 1->"DETONATED";default->"LIMIT / DETONATED";};
            int color=r.status.phase()==2?0xffefb07b:0xffd2b477;
            OrbitalHud.text(g,"BUNKER"+(r.number==0?"":" #"+r.number),x+8,y+6,w-36,color);
            long other=READINGS.values().stream().filter(a->a!=r&&a.status.phase()==0).count();
            if(other>0)OrbitalHud.right(g,"+"+other,x+w-7,y+6,color);
            OrbitalHud.text(g,phase,x+8,y+19,w-16,0xffe2dfcd);
            OrbitalHud.text(g,depthText(r.status),x+8,y+33,w-16,0xffb7c0aa);g.flush();
        }finally{g.pose().popPose();}
    }
}
