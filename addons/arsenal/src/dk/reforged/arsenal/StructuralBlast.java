package dk.reforged.arsenal;

import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.warhead.Warheads;

/** TNT ray-based block damage, executed through Incoming's bounded work queue. */
public final class StructuralBlast {
    public static final float[] POWER={48,32,14,96,38,10,14,96};
    static final ExplosionDamageCalculator BLOCKS_ONLY=new ExplosionDamageCalculator(){
        @Override public java.util.Optional<Float> getBlockExplosionResistance(Explosion explosion,net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.material.FluidState fluid){
            return super.getBlockExplosionResistance(explosion,level,pos,state,fluid).map(raw->BlastMaterials.resistance(raw,level,pos,state));
        }
        @Override public boolean shouldDamageEntity(Explosion explosion,Entity entity){return false;}
        @Override public float getKnockbackMultiplier(Entity entity){return 0;}
        @Override public boolean shouldBlockExplode(Explosion explosion,net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state,float strength){
            // Rays still cross air with vanilla attenuation. Empty positions need no
            // block updates, claim checks, sorting or snapshots for this fireless job.
            return !state.isAir()&&super.shouldBlockExplode(explosion,level,pos,state,strength);
        }
    };
    private static final Method EXPLODE=bridge();
    private static Method bridge(){
        try{
            // Exact Incoming version is pinned. No copied classes or modified upstream jar.
            Method m=Warheads.class.getDeclaredMethod("explode",ServerLevel.class,
                Class.forName("ua.zentix.incoming.warhead.BlastArea"),List.class,Vec3.class,
                float.class,boolean.class,Entity.class,Entity.class,ExplosionDamageCalculator.class);
            m.setAccessible(true);return m;
        }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
    }
    public static void queue(ServerLevel level,Vec3 at,int variant,Entity direct,Entity owner){
        queue(level,at,variant,direct,owner,1);
    }
    public static void queue(ServerLevel level,Vec3 at,int variant,Entity direct,Entity owner,double factor){
        // Retain the old overload for callers; per-launch/world multipliers no longer apply.
        if(variant==7){HydrogenImpact.structure(level,at,direct,owner);return;}
        queueAt(level,at,POWER[variant],direct,owner,BLOCKS_ONLY);
    }
    static void queueAt(ServerLevel level,Vec3 at,float power,Entity direct,Entity owner,ExplosionDamageCalculator calculator){
        try{
            Object job=EXPLODE.invoke(null,level,null,List.of(),at,power,false,direct,owner,calculator);
            ((StructuralRays)job).reforged$denseRays(power);
        }
        catch(ReflectiveOperationException e){throw new IllegalStateException("Incoming structural blast bridge failed",e);}
    }
}
