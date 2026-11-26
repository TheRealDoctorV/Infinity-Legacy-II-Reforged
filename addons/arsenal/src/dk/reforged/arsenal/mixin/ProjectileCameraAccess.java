package dk.reforged.arsenal.mixin;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import ua.zentix.incoming.client.cam.ProjectileCamera;
import ua.zentix.incoming.client.hud.ClientFlights;
@Mixin(value=ProjectileCamera.class,remap=false)
public interface ProjectileCameraAccess {
    @Accessor("SEEN") static java.util.Set<java.util.UUID> reforged$seen(){throw new AssertionError();}
    @Accessor("following") static UUID reforged$following(){throw new AssertionError();}
    @Invoker("follow") static void reforged$follow(ClientFlights.Tracked flight){throw new AssertionError();}
}
