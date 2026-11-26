package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.TacticalRegistry;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ua.zentix.incoming.nuclear.NuclearStrikes;

@Mixin(value=NuclearStrikes.class,remap=false)
public abstract class TacticalLaunchMixin {
    @Redirect(method="launchFrom(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;ZDZLnet/minecraft/world/phys/Vec3;FLjava/util/UUID;I)Z",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/EntityType;create(Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/entity/Entity;"),require=1)
    private static Entity arsenal$tactical(EntityType<?> original,Level level,@Local(argsOnly=true) double yieldKt) {
        return (TacticalRegistry.tactical(yieldKt)?TacticalRegistry.ICBM.get():original).create(level);
    }
    @Redirect(method="launchAt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;ZDZLua/zentix/incoming/strike/LaunchOrigin;Ljava/util/UUID;I)Z",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/EntityType;create(Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/entity/Entity;"),require=1)
    private static Entity arsenal$tacticalSite(EntityType<?> original,Level level,@Local(argsOnly=true) double yieldKt) {
        return (TacticalRegistry.tactical(yieldKt)?TacticalRegistry.ICBM.get():original).create(level);
    }
}
