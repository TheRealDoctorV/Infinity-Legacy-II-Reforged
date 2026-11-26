package dk.reforged.arsenal.client;

import java.util.*;
import dk.reforged.arsenal.*;
import dk.reforged.arsenal.mixin.ProjectileCameraAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.client.cam.ProjectileCamera;
import ua.zentix.incoming.client.hud.ClientFlights;

/** Local presentation only. Incoming continues to own input lock, exit, impact
 * cameras, and the saved player perspective. Never moves the actual player. */
public final class OdinCamera {
    private static final Set<UUID> AUTO_SEEN=new HashSet<>();
    private static Object world;
    private static Marker rig;
    private static UUID mission;
    private static Vec3 lockedPosition,lockedLook;
    private static int afterRelease;
    private static boolean filming;
    private OdinCamera(){}

    public static void beforeNativeTick(){
        var mc=Minecraft.getInstance();
        if(world!=mc.level){world=mc.level;AUTO_SEEN.clear();clearShot();}
        if(mc.level==null||mc.player==null)return;
        // Odin's checkbox owns automatic entry; native auto-camera must not start
        // the sequence early. Manual End selection still uses Incoming normally.
        for(var f:ClientFlights.all())if(MissileSpecs.odin(f.weapon()))ProjectileCameraAccess.reforged$seen().add(f.id);
        UUID following=ProjectileCameraAccess.reforged$following();
        var current=following==null?null:ClientFlights.find(following);
        if(ProjectileCamera.isActive()&&current!=null&&current.entity() instanceof OdinEntity&&mc.options.keyShift.isDown()){
            if(following!=null)AUTO_SEEN.add(following);
            // Let Incoming restore the player's exact saved view and camera type.
            ProjectileCamera.exit();return;
        }
        if(ProjectileCamera.isActive()||mc.screen!=null||mc.options.keyShift.isDown()||!ArsenalConfig.autoOdinCamera())return;
        for(var tracked:ClientFlights.all()){
            if(AUTO_SEEN.contains(tracked.id)||!(tracked.entity() instanceof OdinEntity odin))continue;
            if(!mc.player.getUUID().equals(odin.ownerId())||odin.isRemoved())continue;
            int left=odin.ticksUntilRelease();
            if(left>0&&left<=60){AUTO_SEEN.add(tracked.id);ProjectileCameraAccess.reforged$follow(tracked);break;}
        }
        if(AUTO_SEEN.size()>512){var active=new HashSet<UUID>();for(var f:ClientFlights.all())active.add(f.id);AUTO_SEEN.retainAll(active);}
    }

    public static void afterNativeTick(){
        var mc=Minecraft.getInstance();filming=false;
        if(!ProjectileCamera.isActive()||mc.player==null||mc.level==null){clearShot();return;}
        UUID id=ProjectileCameraAccess.reforged$following();
        var tracked=id==null?null:ClientFlights.find(id);
        if(tracked==null||!(tracked.entity() instanceof OdinEntity odin)||odin.isRemoved()){clearShot();return;}
        if(!id.equals(mission)){clearShot();mission=id;}
        int left=odin.ticksUntilRelease();
        if(left>60||left<0)return;
        if(left==0){
            // Briefly retain the satellite view so the jaws opening and rod's first
            // movement are visible, then hand back to Incoming's onboard camera.
            if(rig==null||++afterRelease>10)return;
        }else{
            afterRelease=0;
            Vec3 platform=odin.position().add(0,SatelliteEntity.ROD_OFFSET,0);
            double angle=Math.toRadians(-odin.cameraHeading()*90);
            // Stay inside even a two-chunk client view distance.
            Vec3 offset=new Vec3(15,-3,22).yRot((float)angle);
            lockedPosition=platform.add(offset);lockedLook=platform.add(0,-3.7,0);
        }
        if(lockedPosition==null)return;
        if(rig==null||rig.level()!=mc.level){rig=EntityType.MARKER.create(mc.level);if(rig==null)return;}
        Vec3 d=lockedLook.subtract(lockedPosition);
        float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));
        rig.moveTo(lockedPosition.x,lockedPosition.y,lockedPosition.z,yaw,pitch);
        rig.setOldPosAndRot();mc.setCameraEntity(rig);filming=true;
    }

    public static boolean filming(){return filming&&rig!=null&&Minecraft.getInstance().getCameraEntity()==rig;}
    public static void clearShot(){rig=null;mission=null;lockedPosition=null;lockedLook=null;afterRelease=0;filming=false;}
}
