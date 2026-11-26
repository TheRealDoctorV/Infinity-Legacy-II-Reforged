package dk.reforged.arsenal.mixin;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ua.zentix.incoming.client.hud.ClientFlights;
import ua.zentix.incoming.client.hud.StrikesHud;
import dk.reforged.arsenal.client.OrbitalClient;
@Mixin(value=StrikesHud.class,remap=false)
public abstract class OrbitalHudMixin {
    @Redirect(method="render",at=@At(value="INVOKE",target="Lua/zentix/incoming/client/hud/ClientFlights;all()Ljava/util/List;"),require=1)
    private static List<ClientFlights.Tracked> orbitalFlights(){return OrbitalClient.nativeFlights(ClientFlights.all());}
}
