package dk.reforged.arsenal.client;

import java.util.*;
import dk.reforged.arsenal.Arsenal;
import dk.reforged.arsenal.mixin.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.nuclear.Detonation;

/** A local visual filter. Keeps native events, warning, sound and radiation state intact. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class NuclearSmokeControl {
    private record Key(ResourceLocation dimension,int id,long time,long seed){}
    private static final Set<Key> HIDDEN=new HashSet<>();
    private static Key key(Detonation d){
        var level=Minecraft.getInstance().level;
        return level==null?null:new Key(level.dimension().location(),d.id(),d.gameTime(),d.seed());
    }
    public static boolean hidden(Detonation d){return HIDDEN.contains(key(d));}
    public static boolean intersects(ClientNuclear.Active a,Vec3 point,int radius){
        // Pall and fog may reach the player while the actual burst is outside the command radius.
        // Hide the complete intersecting visual event, rather than cutting a hole in a volume texture.
        double reach=Math.max(a.pall.extent(a.ticks(0)),a.d.radiusMax()*2);
        return Math.hypot(point.x-a.d.burst().x,point.z-a.d.burst().z)<=radius+reach;
    }
    public static int clearAt(Vec3 point,int radius){
        int count=0;
        for(var a:ClientNuclear.detonations()){
            if(intersects(a,point,radius)&&HIDDEN.add(key(a.d)))count++;
        }
        if(count>0)resetView();
        return count;
    }
    public static void resetView(){
        NuclearDustAccess.reforged$reset();
        NuclearPallAccess.reforged$reset();
        NuclearSkyAccess.reforged$reset();
        NuclearFlashAccess.reforged$reset();
        NuclearLightAccess.reforged$reset();
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        HIDDEN.clear();
        SmokeControl.reset();
    }
}
