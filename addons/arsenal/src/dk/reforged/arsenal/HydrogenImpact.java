package dk.reforged.arsenal;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import ua.zentix.incoming.net.S2C;
import ua.zentix.incoming.warhead.GroundMaterial;
import ua.zentix.incoming.warhead.Warheads;
import ua.zentix.incoming.nuclear.world.CraterJob;
import ua.zentix.incoming.util.Terrain;

/** Fictional wide/shallow gameplay warhead. Uses conventional visual packets and
 * bounded TNT-style work; never schedules nuclear, ash, radiation or fallout effects. */
final class HydrogenImpact {
    static final double RADIUS=84,DEPTH=12,ABOVE=48;
    static boolean envelope(Vec3 point,Vec3 position){
        double radius2=position.subtract(point).horizontalDistanceSqr();
        double bowl=DEPTH*(1-radius2/(RADIUS*RADIUS));
        return radius2<=RADIUS*RADIUS&&position.y>=point.y-bowl&&position.y<=point.y+ABOVE;
    }
    static void queue(ServerLevel level,Vec3 point,MissileEntity missile,UUID ownerId){
        var material=GroundMaterial.sample(level,BlockPos.containing(point));
        // Reuse Incoming's conventional flash, sound and smoothly fading smoke.
        // Calling SurfaceBlast here would also run its deep native crater pass.
        PacketDistributor.sendToPlayersNear(level,null,point.x,point.y,point.z,ua.zentix.incoming.IncomingConfig.SERVER.farRange.get(),
            new S2C.Blast(1,point,material.ordinal(),(float)point.y,level.random.nextLong(),
                Optional.of(missile.getUUID()),missile.weapon().id(),new Vec3(0,-1,0),true,Optional.empty()));
        structure(level,point,missile,ownerId==null?null:level.getPlayerByUUID(ownerId));
    }
    static void structure(ServerLevel level,Vec3 point,Entity direct,Entity owner){
        // The first collision can be a roof or canopy. A shallow bowl relative to
        // that collision may sit entirely above the ground. Resolve the natural
        // surface after its chunks are ready, then anchor the bowl to that terrain.
        Warheads.whenReady(level,point,RADIUS+2,l->groundedStructure(l,groundPoint(l,point),direct,owner));
    }
    static Vec3 groundPoint(ServerLevel level,Vec3 impact){
        int x=BlockPos.containing(impact).getX(),z=BlockPos.containing(impact).getZ();
        int top=Math.min((int)Math.ceil(impact.y),Terrain.height(level,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z));
        // Pure terrain classification query; this does not schedule a nuclear blast,
        // fallout, ash, radiation, or the native deep crater excavation routine.
        int ground=CraterJob.naturalSurface(level,x,z,top);
        return new Vec3(impact.x,ground,impact.z);
    }
    private static void groundedStructure(ServerLevel level,Vec3 point,Entity direct,Entity owner){
        var calculator=new ExplosionDamageCalculator(){
            @Override public Optional<Float> getBlockExplosionResistance(Explosion e,BlockGetter world,BlockPos p,BlockState s,FluidState f){
                if(!envelope(point,p.getCenter()))return Optional.of(Float.MAX_VALUE);
                return StructuralBlast.BLOCKS_ONLY.getBlockExplosionResistance(e,world,p,s,f);
            }
            @Override public boolean shouldBlockExplode(Explosion e,BlockGetter world,BlockPos p,BlockState s,float strength){
                return envelope(point,p.getCenter())&&s.getDestroySpeed(world,p)>=0
                    &&StructuralBlast.BLOCKS_ONLY.shouldBlockExplode(e,world,p,s,strength);
            }
            @Override public boolean shouldDamageEntity(Explosion e,Entity target){return envelope(point,target.position());}
        };
        // The elevated pressure source spreads across the ground. Resistance-driven
        // rays preserve irregular edges; the envelope caps depth even in soft terrain.
        StructuralBlast.queueAt(level,point.add(0,12,0),144,direct,owner,calculator);
    }
}
