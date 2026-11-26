package dk.reforged.arsenal.mixin;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;
import ua.zentix.incoming.client.screen.*;
import ua.zentix.incoming.client.map.MapProjection;
@Mixin(value=MapScreen.class,remap=false)
public interface MapAccess {
    @Accessor("remote") RemoteScreen arsenal$remote();
    @Accessor("pickingLaunch") boolean arsenal$pickingLaunch();
    @Accessor("pickingLaunch") void arsenal$pickingLaunch(boolean picking);
    @Accessor("launchAllowed") boolean arsenal$launchAllowed();
    @Invoker("panel") int arsenal$panel();
    @Invoker("canFire") boolean arsenal$canFire();
    @Invoker("projection") MapProjection arsenal$projection();
    @Invoker("launchButton") void arsenal$launchButton();
    @Invoker("centerOnPlayer") void arsenal$center();
    @Invoker("fitEffects") void arsenal$fit();
    @Accessor("extraContours") boolean arsenal$extra();
    @Accessor("extraContours") void arsenal$extra(boolean extra);
    @Invoker("fire") void arsenal$fire();
    @Invoker("aimPoint") Optional<Vec3> arsenal$aim();
    @Invoker("routeLength") Optional<Double> arsenal$routeLength();
    @Invoker("reach") double arsenal$reach();
}
