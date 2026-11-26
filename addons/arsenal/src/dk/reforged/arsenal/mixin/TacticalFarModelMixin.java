package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.client.flight.FlightTrack;

@Mixin(targets="ua.zentix.incoming.client.far.FarFlightView$Far",remap=false)
public abstract class TacticalFarModelMixin {
    @ModifyExpressionValue(method="<init>",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/ClientWeaponSpec;of(Lua/zentix/incoming/strike/WeaponType;)Lua/zentix/incoming/client/ClientWeaponSpec;"))
    private ClientWeaponSpec arsenal$model(ClientWeaponSpec original,@Local(argsOnly=true) FlightTrack track) {
        return TacticalVisuals.contains(track.id)?TacticalModels.spec():original;
    }
}
