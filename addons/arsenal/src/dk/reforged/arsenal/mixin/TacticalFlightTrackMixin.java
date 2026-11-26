package dk.reforged.arsenal.mixin;
import java.util.List;
import dk.reforged.arsenal.TacticalIcbmEntity;
import dk.reforged.arsenal.client.TacticalVisuals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.flight.FlightTrack;
import ua.zentix.incoming.entity.StrikeProjectile;

@Mixin(value=FlightTrack.class,remap=false)
public abstract class TacticalFlightTrackMixin {
    @Inject(method="record(JLua/zentix/incoming/entity/StrikeProjectile;)V",at=@At("HEAD"))
    private void arsenal$identity(long tick,StrikeProjectile entity,CallbackInfo ci) {
        if(entity instanceof TacticalIcbmEntity)TacticalVisuals.mark(List.of(entity.getUUID()));
    }
}
