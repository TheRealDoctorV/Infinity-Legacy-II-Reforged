package dk.reforged.arsenal.client;

import java.util.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dk.reforged.arsenal.Arsenal;
import dk.reforged.arsenal.ArsenalConfig;
import dk.reforged.arsenal.mixin.*;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import ua.zentix.incoming.client.fx.BlastTime;
import ua.zentix.incoming.client.fx.smoke.*;

/** Local rendering only: never removes blocks, entities, fire, or server damage. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class SmokeControl {
    private record Region(Vec3 centre,double radius,long until){}
    private static final List<Region> REGIONS=new ArrayList<>();
    private static net.minecraft.client.multiplayer.ClientLevel regionLevel;
    public static double opacity(double ticks){return opacity(ticks,ArsenalConfig.smokeTicks());}
    public static double opacity(double ticks,double life){
        if(life<=0)return 0;
        // Thin throughout most of the lifetime, with a flat slope at both ends.
        // Squaring the remaining mass also lets dense clouds become transparent before expiry.
        double t=Math.clamp((ticks/life-.2)/.8,0.0,1.0);
        double remaining=1-t*t*(3-2*t);
        return remaining*remaining;
    }
    public static boolean suppressed(double x,double y,double z){
        if(regionLevel!=Minecraft.getInstance().level)return false;
        return REGIONS.stream().anyMatch(r->r.until>BlastTime.ticks()&&r.centre.distanceToSqr(x,y,z)<=r.radius*r.radius);
    }
    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event){
        for(String root:List.of("incoming","reforged"))
            event.getDispatcher().register(Commands.literal(root).then(Commands.literal("clearsmoke")
                .executes(c->clear(256)).then(Commands.argument("radius",IntegerArgumentType.integer(1,2048))
                .executes(c->clear(IntegerArgumentType.getInteger(c,"radius"))))));
    }
    public static int clear(int radius){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return 0;
        suppressAt(mc.player.position(),radius);
        mc.player.displayClientMessage(Component.literal("Incoming smoke, dust and nuclear clouds cleared within "+radius+" blocks. Cleared nuclear clouds stay hidden until you leave the server; new smoke is suppressed here for 60 seconds."),false);
        return 1;
    }
    public static void suppressAt(Vec3 centre,int radius){
        if(regionLevel!=Minecraft.getInstance().level){REGIONS.clear();regionLevel=Minecraft.getInstance().level;}
        REGIONS.add(new Region(centre,radius,BlastTime.ticks()+1200));
        if(REGIONS.size()>16)REGIONS.removeFirst();
        pruneNuclear();prune();
    }
    public static void reset(){REGIONS.clear();regionLevel=null;}
    public static void pruneNuclear(){
        if(regionLevel!=Minecraft.getInstance().level){reset();return;}
        for(var r:REGIONS)if(r.until>BlastTime.ticks())NuclearSmokeControl.clearAt(r.centre,(int)r.radius);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(Minecraft.getInstance().level==null){REGIONS.clear();return;}
        REGIONS.removeIf(r->r.until<=BlastTime.ticks());pruneNuclear();prune();
    }
    public static void prune(){
        BlastCloudsAccessor.reforged$events().removeIf(obj->{
            BlastCloud c=(BlastCloud)obj;Vec3 p=c.reforged$position();
            if(!((SmokeGrid.Source)obj).ended()&&BlastTime.ticks()-c.reforged$born()<ArsenalConfig.smokeTicks()&&!suppressed(p.x,p.y,p.z))return false;
            c.reforged$clear();
            if(c.reforged$pendingSound())BlastCloudsAccessor.reforged$sounds().add(obj);
            return true;
        });
        Set<SmokeGrid.Source> removed=Collections.newSetFromMap(new IdentityHashMap<>());
        SmokeGridAccessor.reforged$sources().removeIf(s->{
            boolean clear=s.ended();
            if(!clear&&!REGIONS.isEmpty()){
                SmokeBounds b=new SmokeBounds();
                if(s.bounds(SmokeGrid.seconds(0),b)&&!b.empty())
                    clear=REGIONS.stream().anyMatch(r->b.distanceSquared(r.centre.x,r.centre.y,r.centre.z)<=r.radius*r.radius);
            }
            if(clear){if(s instanceof BlastCloud c)c.reforged$clear();removed.add(s);}
            return clear;
        });
        SmokeGridAccessor.reforged$inGrid().removeAll(removed);
    }
    public static SmokeGrid.Sink fading(SmokeGrid.Sink out,double alpha){
        return new SmokeGrid.Sink(){
            public void look(SmokeGrid.Look look,double frame){out.look(look,frame);}
            public void segment(double x,double y,double z,double ax,double ay,double az,double sh,double sv,
                double soot,double dust,double water,float r,float g,float b,double kelvin,double rise){
                out.segment(x,y,z,ax,ay,az,sh,sv,soot*alpha,dust*alpha,water*alpha,r,g,b,kelvin,rise);
            }
        };
    }
}
