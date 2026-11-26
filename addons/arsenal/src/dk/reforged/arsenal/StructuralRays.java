package dk.reforged.arsenal;

import java.util.concurrent.ConcurrentHashMap;

/** Opt-in sampling density for our large TNT-style blasts, not native Incoming weapons. */
public interface StructuralRays {
    void reforged$denseRays(float power);
    int reforged$rayCount();

    final class Directions {
        private static final ConcurrentHashMap<Integer,double[][]> CACHE=new ConcurrentHashMap<>();
        private Directions(){}
        public static double[][] forPower(float power){
            int side=Math.clamp(((int)Math.ceil(power)+7)/8*8,32,80);
            return CACHE.computeIfAbsent(side,Directions::create);
        }
        private static double[][] create(int side){
            int count=side*side*side-(side-2)*(side-2)*(side-2);
            double[][] directions=new double[3][count];
            // Equal-area spherical samples avoid the square rings cast onto shallow
            // terrain by cube-face grids. Incoming still randomizes each ray's energy
            // and marches through actual block resistance; this is not a sphere cutout.
            double goldenAngle=Math.PI*(3-Math.sqrt(5));
            for(int i=0;i<count;i++){
                double y=1-2*(i+.5)/count,r=Math.sqrt(1-y*y),angle=i*goldenAngle;
                directions[0][i]=Math.cos(angle)*r;directions[1][i]=y;directions[2][i]=Math.sin(angle)*r;
            }
            return directions;
        }
    }
}
