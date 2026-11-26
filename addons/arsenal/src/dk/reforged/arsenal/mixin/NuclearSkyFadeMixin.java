package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.nuclear.ClientNuclear;

@Mixin(targets="ua.zentix.incoming.client.nuclear.NukeSky",remap=false)
public abstract class NuclearSkyFadeMixin {
    @Shadow private static float rain;
    @Shadow private static boolean rainTarget;
    @ModifyExpressionValue(method="fogColor",at=@At(value="INVOKE",target="Ljava/lang/Math;exp(D)D"))
    private static double reforged$dust(double original,@Local ClientNuclear.Active a,@Local(ordinal=0) float partial) {
        return original*NuclearSmokeFade.opacity(a,partial);
    }
    @Inject(method="tick",at=@At("RETURN"))
    private static void reforged$rain(ClientLevel level,CallbackInfo ci) {
        var cam=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double maximum=0;
        for(var a:ClientNuclear.detonations())if(!rainTarget||a.d.blackRainAt(cam.x,cam.z,a.clockSeconds(0)))
            maximum=Math.max(maximum,NuclearSmokeFade.opacity(a,0));
        // Cap only the visual rain/fog value. Native rainTarget, radiation and audio remain intact.
        rain=Math.min(rain,(float)maximum);
    }
}
