package dk.ilii.ragdoll;

import com.raiiiden.ragdollified.RagdollPart;
import com.raiiiden.ragdollified.api.RagdollImpulse;
import com.raiiiden.ragdollified.config.RagdollifiedConfig;
import com.raiiiden.ragdollifiedamp.config.AmputationConfig;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/** Game-feel probabilities, not real-world ballistics. No damage/health input. */
public final class CaliberAmputation {
    private static final ThreadLocal<Double> CURRENT = new ThreadLocal<>();
    // Existing cartridge impulse profile -> sever chance (alive/death/corpse).
    private static final double[][] CURVE = {
        {.25, .002, .005}, {1, .025, .08}, {1.35, .07, .15},
        {1.65, .15, .25}, {2.15, .30, .40}, {2.5, .45, .55},
        {3.3, .90, .90}, {4.4, .98, .98}, {5, .98, .98}
    };
    private CaliberAmputation() {}
    public static Double current() { return CURRENT.get(); }
    public static Double enter(Double factor) {
        Double previous=CURRENT.get();
        if(factor==null) CURRENT.remove(); else CURRENT.set(factor);
        return previous;
    }
    public static void restore(Double previous) { enter(previous); }
    public static Double fromSource(DamageSource source) {
        if(source==null || !(source.getDirectEntity() instanceof EntityKineticBullet bullet)) return null;
        return CaliberImpulse.factor(CaliberImpulse.ammo(bullet,bullet.getGunId()));
    }
    /** Native projectile packets already carry caliber-weighted strength.
     * Verify their vector construction before decoding; ordinary melee retains its rules.
     * Pellet volley scaling remains in the strength, so pellets cannot multiply the chance.
     */
    public static Double fromCorpseImpulse(RagdollImpulse hit) {
        if(hit==null || hit.impulse()==null || hit.part()==null) return null;
        double strength=hit.sourceDamage();
        if(!Double.isFinite(strength) || strength<=0 || strength>50) return null;
        Vec3 ray=hit.impulse().subtract(0,strength*.08,0);
        double length=ray.length();
        if(!Double.isFinite(length) || Math.abs(length-strength)>Math.max(.001,strength*.001)) return null;
        double base=RagdollifiedConfig.get(RagdollifiedConfig.HIT_IMPULSE_BODY);
        if(!Double.isFinite(base) || base<=0) return null;
        double factor=strength/(base*(hit.part()==RagdollPart.HEAD?1.25:1));
        return Math.max(.25,Math.min(5,factor));
    }
    public static double probability(double factor,boolean alive) {
        if(!Double.isFinite(factor)) return 0;
        int column=alive?1:2;
        if(factor<=CURVE[0][0]) return CURVE[0][column];
        for(int i=1;i<CURVE.length;i++) if(factor<=CURVE[i][0]) {
            double t=(factor-CURVE[i-1][0])/(CURVE[i][0]-CURVE[i-1][0]);
            return CURVE[i-1][column]+t*(CURVE[i][column]-CURVE[i-1][column]);
        }
        return .98;
    }
    public static double chance(RagdollPart part,double armor,boolean alive) {
        return chance(part,armor,alive?0:1);
    }
    public static double corpseChance(RagdollPart part,double armor) { return chance(part,armor,2); }
    private static double chance(RagdollPart part,double armor,int stage) {
        boolean alive=stage==0;
        Double factor=current();
        if(factor==null || part==null || !part.isSeverable() || !Double.isFinite(armor)) return 0;
        if(part==RagdollPart.HEAD && !AmputationConfig.HEADSHOTS_DECAPITATE.get()) return 0;
        double weight=AmputationConfig.partWeight(part);
        if(weight<=0) return 0; // Explicit per-part opt-out still wins.
        // Heavy cartridges overcome the default head/leg chance reduction.
        double heavy=Math.max(0,Math.min(1,(factor-2.5)/.8));
        weight=weight+(1-weight)*heavy;
        double protection=Math.max(0,Math.min(1,armor));
        double unarmored=alive?AmputationConfig.ALIVE_CHANCE_UNARMORED.get():AmputationConfig.DEATH_CHANCE_UNARMORED.get();
        double armored=alive?AmputationConfig.ALIVE_CHANCE_ARMORED.get():AmputationConfig.DEATH_CHANCE_ARMORED.get();
        if(stage==2){unarmored=AmputationConfig.DEAD_CHANCE_UNARMORED.get();armored=AmputationConfig.DEAD_CHANCE_ARMORED.get();}
        if(unarmored<=0) return 0;
        double armorMultiplier=1-protection+protection*Math.min(1,armored/unarmored);
        return Math.min(.98,probability(factor,alive)*weight*armorMultiplier);
    }
    /** Add power along the bullet; retain hop/scatter and the user's speed cap. */
    public static Vec3 launch(Vec3 original,RagdollPart part,Vec3 direction) {
        Double factor=current();
        if(factor==null || direction==null || direction.lengthSqr()<1e-8) return original;
        Vec3 ray=direction.normalize();
        double partScale=part==RagdollPart.HEAD?.55:1;
        double force=AmputationConfig.LIMB_DETACH_FORCE.get()*partScale;
        Vec3 result=original.add(ray.scale(force*(factor-1)));
        double limit=AmputationConfig.LIMB_MAX_LAUNCH_SPEED.get();
        double length=result.length();
        if(!Double.isFinite(length)) return original;
        return length>limit?result.scale(limit/length):result;
    }
}
