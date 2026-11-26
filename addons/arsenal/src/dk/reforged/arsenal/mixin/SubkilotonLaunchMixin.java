package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.strike.StrikeService;
@Mixin(value=StrikeService.class,remap=false)
public abstract class SubkilotonLaunchMixin {
    @ModifyArg(method="launchIcbm(Lnet/minecraft/server/level/ServerLevel;Lua/zentix/incoming/target/Target;Lnet/minecraft/world/phys/Vec3;Lua/zentix/incoming/strike/Loadout$Nuke;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/UUID;Lua/zentix/incoming/strike/LaunchOrigin;I)Lua/zentix/incoming/strike/StrikeService$Result;",at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/NuclearStrikes;launch(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;ZDZLnet/minecraft/server/level/ServerPlayer;I)Z"),index=3)
    private static double launch(double encoded){return SubkilotonYield.loadoutArgument(encoded);}
    @ModifyArg(method="launchIcbm(Lnet/minecraft/server/level/ServerLevel;Lua/zentix/incoming/target/Target;Lnet/minecraft/world/phys/Vec3;Lua/zentix/incoming/strike/Loadout$Nuke;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/UUID;Lua/zentix/incoming/strike/LaunchOrigin;I)Lua/zentix/incoming/strike/StrikeService$Result;",at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/NuclearStrikes;launchAt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;ZDZLua/zentix/incoming/strike/LaunchOrigin;Ljava/util/UUID;I)Z"),index=3)
    private static double launchAt(double encoded){return SubkilotonYield.loadoutArgument(encoded);}
}
