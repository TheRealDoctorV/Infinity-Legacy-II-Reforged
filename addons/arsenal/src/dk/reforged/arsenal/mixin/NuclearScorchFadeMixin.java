package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearPuff;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.fx.smoke.SmokeGrid;
import ua.zentix.incoming.nuclear.Detonation;

@Mixin(targets="ua.zentix.incoming.client.nuclear.FlashAftermath$Smoke",remap=false)
public abstract class NuclearScorchFadeMixin {
    @Shadow @Final private Detonation d;
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/smoke/SmokeGrid;add(Lua/zentix/incoming/client/fx/smoke/SmokeGrid$Source;)V"))
    private void reforged$tag(SmokeGrid.Source source,@Local(argsOnly=true) int ticks) {
        ((NuclearPuff)source).reforged$nuclear(d,ticks);SmokeGrid.add(source);
    }
}
