package dk.reforged.arsenal.mixin;
import java.util.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;
import ua.zentix.incoming.client.screen.RemoteScreen;
import ua.zentix.incoming.strike.*;
@Mixin(value=RemoteScreen.class,remap=false)
public interface RemoteAccess {
    @Accessor("loadout") Loadout arsenal$loadout();
    @Accessor("aircraft") UUID arsenal$aircraft();
    @Accessor("aircraft") void arsenal$aircraft(UUID id);
    @Accessor("choices") List<?> arsenal$choices();
    @Accessor("validYield") void arsenal$validYield(boolean valid);
    @Invoker("commit") void arsenal$commit(Loadout loadout);
    @Invoker("openConfig") void arsenal$config();
    @Invoker("fire") void arsenal$fire(Waypoints via,Optional<Vec3> from);
    @Invoker("launchFrom") Optional<Vec3> arsenal$launchFrom();
    @Invoker("linked") int arsenal$linked();
}
