package dk.reforged.arsenal;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/** Smooth game trajectory: horizontal entry tangent, near-vertical terminal tangent. */
final class TopAttackPath {
    private static final int SAMPLES=96;
    final Vec3 start,first,second,target;
    private final double[] lengths=new double[SAMPLES+1];
    double travelled;
    TopAttackPath(Vec3 start,Vec3 forward,Vec3 target){
        this(start,start.add(forward.normalize().scale(Math.max(40,start.subtract(target).horizontalDistance()*.5))),
            target.add(0,Math.max(32,(start.y-target.y)*.55),0),target,0);
    }
    private TopAttackPath(Vec3 start,Vec3 first,Vec3 second,Vec3 target,double travelled){
        this.start=start;this.first=first;this.second=second;this.target=target;
        Vec3 previous=start;
        for(int i=1;i<=SAMPLES;i++){Vec3 next=point(i/(double)SAMPLES);lengths[i]=lengths[i-1]+previous.distanceTo(next);previous=next;}
        this.travelled=Math.max(0,Math.min(length(),travelled));
    }
    double length(){return lengths[SAMPLES];}
    static double estimate(double horizontal,double height){
        double length=0,px=0,py=0;
        for(int i=1;i<=16;i++){double t=i/16.0,u=1-t;
            double x=3*u*u*t*horizontal*.5+3*u*t*t*horizontal+t*t*t*horizontal;
            double y=-height*(3*u*t*t*.45+t*t*t);
            length+=Math.hypot(x-px,y-py);px=x;py=y;
        }return length;
    }
    double remaining(){return Math.max(0,length()-travelled);}
    Vec3 point(double t){double u=1-t;return start.scale(u*u*u).add(first.scale(3*u*u*t)).add(second.scale(3*u*t*t)).add(target.scale(t*t*t));}
    Vec3 atDistance(double distance){
        double d=Math.max(0,Math.min(length(),distance));int i=1;while(i<SAMPLES&&lengths[i]<d)i++;
        double f=(d-lengths[i-1])/Math.max(1e-9,lengths[i]-lengths[i-1]);return point((i-1+f)/SAMPLES);
    }
    CompoundTag save(){var t=new CompoundTag();put(t,"start",start);put(t,"first",first);put(t,"second",second);put(t,"target",target);t.putDouble("travelled",travelled);return t;}
    static TopAttackPath load(CompoundTag t){return new TopAttackPath(get(t,"start"),get(t,"first"),get(t,"second"),get(t,"target"),t.getDouble("travelled"));}
    private static void put(CompoundTag t,String k,Vec3 v){t.putDouble(k+"x",v.x);t.putDouble(k+"y",v.y);t.putDouble(k+"z",v.z);}
    private static Vec3 get(CompoundTag t,String k){return new Vec3(t.getDouble(k+"x"),t.getDouble(k+"y"),t.getDouble(k+"z"));}
}
