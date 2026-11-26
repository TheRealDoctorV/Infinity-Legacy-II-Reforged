package dk.reforged.arsenal.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import ua.zentix.incoming.client.flight.FlightTrack;
@Mixin(targets="ua.zentix.incoming.client.far.FarFlightView$Far",remap=false)
public interface LaunchFlightAccessor {
    @Accessor("track") FlightTrack reforged$track();
}
