package dk.reforged.arsenal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;

/** Small entry channel; keeps Incoming's explosion queue and protection events. */
final class BunkerBreach {
    static void queueTrack(ServerLevel level,Vec3 entry,Vec3 end,MissileEntity missile){
        if(!ua.zentix.incoming.IncomingConfig.SERVER.blockDamage.get())return;
        Vec3 delta=end.subtract(entry);double length=Math.min(FlightOptions.MAX_DEPTH+2,delta.length());
        for(double d=.5;d<=length;d+=1.5)queue(level,entry.add(delta.normalize().scale(d)),missile);
    }
    static void queue(ServerLevel level,Vec3 at,MissileEntity missile){
        var calculator=new ExplosionDamageCalculator(){
            @Override public Optional<Float> getBlockExplosionResistance(Explosion e,BlockGetter w,BlockPos p,BlockState s,FluidState f){return StructuralBlast.BLOCKS_ONLY.getBlockExplosionResistance(e,w,p,s,f);}
            @Override public boolean shouldBlockExplode(Explosion e,BlockGetter w,BlockPos p,BlockState s,float strength){
                return p.getCenter().distanceToSqr(at)<2.25&&s.getDestroySpeed(w,p)>=0&&StructuralBlast.BLOCKS_ONLY.shouldBlockExplode(e,w,p,s,strength);
            }
            @Override public boolean shouldDamageEntity(Explosion e,Entity entity){return false;}
        };
        StructuralBlast.queueAt(level,at,10,missile,missile.ownerId()==null?null:level.getPlayerByUUID(missile.ownerId()),calculator);
    }
}
