package dk.reforged.arsenal.client;

import ua.zentix.incoming.nuclear.Detonation;
import ua.zentix.incoming.nuclear.model.CloudModel;
import ua.zentix.incoming.nuclear.model.MushroomModel;

/** Client presentation proportions. All physical/lighting clocks and effect lifetimes stay native. */
public final class MushroomShapeVisual {
    private MushroomShapeVisual() {}

    private static double blend(double realSeconds) {
        double u=Math.clamp(realSeconds/2.0,0,1);
        return u*u*(3-2*u);
    }

    public static MushroomModel.Shape shape(MushroomModel.Shape s,Detonation d,double ticks) {
        if(s==null)return null;
        // Leave the initial fireball intact, then continuously shorten the late vertical plume.
        double f=blend(ticks/20)*MushroomModel.rollUp(s.t(),d.yieldKt(),d.surface());
        if(f<=0)return s;
        double hob=Math.max(0,d.hobMetres());
        double sx=1+0.35*f;
        double radius=s.capR()*sx;
        double goal=Math.min(1,2.5*radius/Math.max(1,s.top()-hob));
        double sy=1+(goal-1)*f;
        double stem=1-0.30*f;
        return new MushroomModel.Shape(s.t(),s.life(),y(s.top(),hob,sy),y(s.capBottom(),hob,sy),
            y(s.capY(),hob,sy),radius,s.ringR()*sx,s.ringA()*sx,s.ringB()*sy,
            y(s.domeY(),hob,sy),s.domeR()*sx,s.domeH()*sy,s.capDrops(),s.capNo2(),
            s.stemTop()<=0?0:y(s.stemTop(),hob,sy),s.stemR()*stem,s.stemTau(),s.lowDust(),
            s.skirtR(),s.skirtW(),Math.min(s.skirtH(),Math.max(1,(s.top()-hob)*sy*0.12)),
            s.skirtTau(),y(s.endTop(),hob,sy));
    }

    private static double y(double height,double hob,double scale) {return hob+(height-hob)*scale;}

    /** Shared by GPU packing, shadow bounds, frustum bounds, and the sprite/lighting centre. */
    public static double drift(Detonation d,double physicalSeconds) {
        double nativeDistance=d.blocks(d.windSpeed()*physicalSeconds);
        double f=blend(physicalSeconds*d.scale())*MushroomModel.rollUp(physicalSeconds,d.yieldKt(),d.surface());
        double limit=Math.max(1,0.30*d.blocks(CloudModel.capRadius(d.yieldKt())));
        double restrained=limit*Math.tanh(nativeDistance*0.18/limit);
        return nativeDistance+(restrained-nativeDistance)*f;
    }
}
