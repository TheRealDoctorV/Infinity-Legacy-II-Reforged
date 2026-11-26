package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.client.fx.layer.PallPass;

@Mixin(targets="ua.zentix.incoming.client.nuclear.FireStorms",remap=false)
public abstract class NuclearFireSmokeFadeMixin {
    @Inject(method="slot",at=@At("RETURN"))
    private static void reforged$fire(ClientNuclear.Active a,int k,Vec3 eye,float partial,float clouds,PallPass.Frame f,CallbackInfo ci) {
        float fade=(float)NuclearSmokeFade.opacity(a,partial);
        var p=(k==0?f.fire0:f.fire1).params;
        p.m21(p.m21()*fade).m20(p.m20()*fade).m13(p.m13()*fade);
    }
    @ModifyExpressionValue(method="whirls",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/nuclear/FireStorm$Whirl;strength(D)D"))
    private static double reforged$whirl(double strength,@Local ClientNuclear.Active a,@Local(argsOnly=true) float partial) {
        return strength*NuclearSmokeFade.opacity(a,partial);
    }
}
