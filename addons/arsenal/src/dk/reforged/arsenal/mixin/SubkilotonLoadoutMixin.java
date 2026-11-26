package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.strike.Loadout;
@Mixin(value=Loadout.Nuke.class,remap=false)
public abstract class SubkilotonLoadoutMixin {
    @Redirect(method="<init>(IZZ)V",at=@At(value="INVOKE",target="Lnet/minecraft/util/Mth;clamp(III)I"))
    private static int preserveFraction(int value,int min,int max){return SubkilotonYield.canonical(value);}
}
