package dk.reforged.arsenal;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.IncomingConfig;
import ua.zentix.incoming.warhead.Warheads;

/** A narrow penetration track made from overlapping, resistance-driven TNT rays. */
final class OdinImpact {
    static final int MAX_DEPTH=192;
    static void queue(ServerLevel level,Vec3 point,OdinEntity direct,UUID ownerId){
        // One modest entry flash, not a surface warhead the size of Siege.
        Warheads.detonate(level,direct.weapon(),point,direct,ownerId);
        if(!IncomingConfig.SERVER.blockDamage.get())return;
        var probe=new Explosion(level,direct,point.x,point.y,point.z,14,false,Explosion.BlockInteraction.DESTROY);
        double budget=MAX_DEPTH;int floor=BlockPos.containing(point).getY();
        for(int depth=1;depth<=MAX_DEPTH;depth++){
            var pos=BlockPos.containing(point.add(0,-depth,0));
            if(!level.isInWorldBounds(pos)||!level.getWorldBorder().isWithinBounds(pos)||!level.hasChunkAt(pos))break;
            var state=level.getBlockState(pos);
            if(state.getDestroySpeed(level,pos)<0)break;
            float resistance=StructuralBlast.BLOCKS_ONLY.getBlockExplosionResistance(probe,level,pos,state,state.getFluidState()).orElse(0f);
            budget-=Math.max(1,resistance/6.0);
            if(budget<0)break;
            floor=pos.getY();
        }
        final int bottom=floor;
        var calculator=new ExplosionDamageCalculator(){
            @Override public Optional<Float> getBlockExplosionResistance(Explosion explosion,BlockGetter world,BlockPos pos,BlockState state,FluidState fluid){
                return StructuralBlast.BLOCKS_ONLY.getBlockExplosionResistance(explosion,world,pos,state,fluid);
            }
            @Override public boolean shouldBlockExplode(Explosion explosion,BlockGetter world,BlockPos pos,BlockState state,float strength){
                return pos.getY()>=bottom&&StructuralBlast.BLOCKS_ONLY.shouldBlockExplode(explosion,world,pos,state,strength);
            }
            @Override public boolean shouldDamageEntity(Explosion e,net.minecraft.world.entity.Entity target){return false;}
        };
        var owner=ownerId==null?null:level.getPlayerByUUID(ownerId);
        for(double depth=0;point.y-depth>=bottom+.5;depth+=2.5){
            double jitterX=depth==0?0:(level.random.nextDouble()-.5)*1.2;
            double jitterZ=depth==0?0:(level.random.nextDouble()-.5)*1.2;
            float power=12+level.random.nextFloat()*3;
            StructuralBlast.queueAt(level,point.add(jitterX,-depth,jitterZ),power,direct,owner,calculator);
        }
    }
}
