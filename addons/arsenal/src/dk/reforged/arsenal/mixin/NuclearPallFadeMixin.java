package dk.reforged.arsenal.mixin;
import java.util.List;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ua.zentix.incoming.client.nuclear.ClientNuclear;

@Mixin(targets="ua.zentix.incoming.client.nuclear.NukePall",remap=false)
public abstract class NuclearPallFadeMixin {
    @ModifyExpressionValue(method={"tick","frame"},at=@At(value="INVOKE",target="Lua/zentix/incoming/client/nuclear/ClientNuclear;detonations()Ljava/util/List;"))
    private static List<ClientNuclear.Active> reforged$visible(List<ClientNuclear.Active> all) {
        return NuclearSmokeFade.visible(all);
    }
}
