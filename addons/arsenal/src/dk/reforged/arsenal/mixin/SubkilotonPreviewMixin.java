package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import java.util.OptionalInt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.nuclear.model.ImpactPreview;
@Mixin(value=ImpactPreview.class,remap=false)
public abstract class SubkilotonPreviewMixin {
    @Inject(method="parseYield",at=@At("HEAD"),cancellable=true)
    private static void parse(String text,int cap,CallbackInfoReturnable<OptionalInt> cir){cir.setReturnValue(SubkilotonYield.parse(text,cap));}
    @Inject(method="yieldText",at=@At("HEAD"),cancellable=true)
    private static void display(int value,CallbackInfoReturnable<String> cir){
        if(SubkilotonYield.fractional(value))cir.setReturnValue(SubkilotonYield.input(value)+" kt");
    }
}
