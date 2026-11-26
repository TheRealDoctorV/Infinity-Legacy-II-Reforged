package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.zentix.incoming.client.nuclear.PallField;

@Mixin(value=PallField.class,remap=false)
public abstract class NuclearPallFieldFadeMixin {
    @Inject(method={"dust","spray","haze"},at=@At("RETURN"))
    private void reforged$density(int bin,double ticks,double[] out,CallbackInfo ci) {
        out[0]*=NuclearSmokeFade.opacity(ticks);
    }
    @Inject(method="surge",at=@At("RETURN"))
    private void reforged$surge(double ticks,double[] out,CallbackInfoReturnable<Boolean> cir) {
        if(cir.getReturnValue())out[2]*=NuclearSmokeFade.opacity(ticks);
    }
    @Inject(method={"ashRate","paperRate"},at=@At("RETURN"),cancellable=true)
    private void reforged$ash(double x,double z,double ticks,PallField.Water water,CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue()*NuclearSmokeFade.opacity(ticks));
    }
}
