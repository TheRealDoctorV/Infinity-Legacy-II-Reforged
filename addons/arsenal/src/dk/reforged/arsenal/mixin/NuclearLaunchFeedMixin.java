package dk.reforged.arsenal.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.entity.FlightPhase;
import ua.zentix.incoming.strike.WeaponType;
@Mixin(targets="ua.zentix.incoming.client.far.FarFlightView",remap=false)
public abstract class NuclearLaunchFeedMixin {
    @Inject(method="launch",at=@At("HEAD"),cancellable=true)
    private static void reforged$stopGroundFeed(@Coerce Object far,long tick,ClientWeaponSpec.Stage stage,CallbackInfo ci) {
        var track=((LaunchFlightAccessor)far).reforged$track();
        // After two ignition seconds and six boost seconds the rocket has left its launch cloud.
        // Keep exhaust/trail rendering, but never create a replacement ground cloud later in flight.
        if(track.weapon==WeaponType.NUKE&&FlightPhase.byId(track.phase(tick))==FlightPhase.BOOST&&track.phaseAge(tick)>=120)ci.cancel();
    }
}
