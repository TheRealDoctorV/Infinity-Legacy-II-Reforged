package dk.reforged.arsenal.mixin;
import java.util.UUID;
import dk.reforged.arsenal.*;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.entity.StrikeProjectile;
import ua.zentix.incoming.strike.*;
import ua.zentix.incoming.target.Target;
@Mixin(value=StrikeService.class,remap=false)
public abstract class OrbitalLaunchMixin {
    @Inject(method="launchGuided(Lnet/minecraft/server/level/ServerLevel;Lua/zentix/incoming/strike/WeaponType;Lua/zentix/incoming/target/Target;Lnet/minecraft/world/phys/Vec3;FLjava/util/UUID;Lnet/minecraft/server/level/ServerPlayer;Lua/zentix/incoming/strike/StrikeService$Stand;Lua/zentix/incoming/strike/Waypoints;D)Lua/zentix/incoming/entity/StrikeProjectile;",at=@At("HEAD"),cancellable=true)
    private static void orbit(ServerLevel level,WeaponType weapon,Target target,Vec3 point,float yaw,UUID owner,ServerPlayer shooter,@Coerce Object stand,Waypoints via,double lane,CallbackInfoReturnable<StrikeProjectile> ci){
        if(!MissileSpecs.odin(weapon))return;
        var p=Arsenal.MISSILES.get(6).get().create(level);
        p.launch(point,new Target.Point(point),point,owner);p.setRoute(null);
        ua.zentix.incoming.strike.VirtualFlights.launch(level,p);ci.setReturnValue(p);
    }
}
