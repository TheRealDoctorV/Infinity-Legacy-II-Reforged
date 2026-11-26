package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.client.MushroomShapeVisual;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.nuclear.Detonation;
import ua.zentix.incoming.nuclear.model.MushroomModel;

@Mixin(targets="ua.zentix.incoming.client.nuclear.MushroomField",remap=false)
public abstract class NuclearMushroomShapeMixin {
    @Inject(method="shape",at=@At("RETURN"),cancellable=true)
    private static void reforged$shape(ClientNuclear.Active a,float partial,CallbackInfoReturnable<MushroomModel.Shape> cir) {
        // Null is the native expired-shape sentinel, also respected by the far fireball sprite.
        cir.setReturnValue(NuclearSmokeFade.opacity(a,partial)<=0?null:
            MushroomShapeVisual.shape(cir.getReturnValue(),a.d,a.ticks(partial)));
    }
    @Inject(method="drift",at=@At("RETURN"))
    private static void reforged$wind(Detonation d,double time,double[] out,CallbackInfo ci) {
        double wind=MushroomShapeVisual.drift(d,time);
        out[0]=Math.cos(d.windDir())*wind;out[1]=Math.sin(d.windDir())*wind;
    }
    @Inject(method="driftAlong",at=@At("RETURN"),cancellable=true)
    private static void reforged$centre(Detonation d,MushroomModel.Shape s,CallbackInfoReturnable<Double> cir) {
        double share=MushroomModel.driftShare(d.blocks(s.capY()),Math.max(d.blocks(s.endTop()),1));
        cir.setReturnValue(MushroomShapeVisual.drift(d,s.t())*share);
    }
}
