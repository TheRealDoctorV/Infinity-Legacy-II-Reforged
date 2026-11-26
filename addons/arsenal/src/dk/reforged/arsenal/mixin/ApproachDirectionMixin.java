package dk.reforged.arsenal.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dk.reforged.arsenal.FlightOptions;
import dk.reforged.arsenal.MissileSpecs;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ua.zentix.incoming.strike.StrikeService;
import ua.zentix.incoming.strike.WeaponType;

/** Choose the native course before it computes both the spawn and the route. */
@Mixin(value=StrikeService.class,remap=false)
public abstract class ApproachDirectionMixin {
    @ModifyExpressionValue(method="launchGuided",at=@At(value="INVOKE",
        target="Lua/zentix/incoming/util/Local;horizontal(F)Lnet/minecraft/world/phys/Vec3;"),require=1)
    private static Vec3 fromDirection(Vec3 nativeHeading,@Local(argsOnly=true) WeaponType weapon) {
        FlightOptions options=FlightOptions.CONTEXT.get();
        if(!MissileSpecs.ours(weapon)||MissileSpecs.odin(weapon)||!options.enabled())return nativeHeading;
        // Minecraft north is -Z. The native planner wants the direction of travel,
        // so "from North" is a southbound course. Explicit map routes retain priority.
        return switch(options.direction()) {
            case 1 -> new Vec3(0,0,1);
            case 2 -> new Vec3(-1,0,0);
            case 3 -> new Vec3(0,0,-1);
            case 4 -> new Vec3(1,0,0);
            default -> nativeHeading;
        };
    }
}
