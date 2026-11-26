package dk.reforged.arsenal.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import dk.reforged.arsenal.radiation.RadiationCleanupData;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ua.zentix.incoming.nuclear.Detonation;
import ua.zentix.incoming.nuclear.radiation.RadiationTicker;

@Mixin(value=RadiationTicker.class,remap=false)
public abstract class RadiationPlayerCleanupMixin {
    // Preserve the original list and matching Clocks indexes. Only mask each source at this position.
    @WrapOperation(method="tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/List;Lua/zentix/incoming/nuclear/radiation/RadiationTicker$Clocks;)V",
        at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/Detonation;falloutRateAt(DDD)D"),require=1)
    private static double reforged$rate(Detonation d,double x,double z,double seconds,Operation<Double> original,@Local(argsOnly=true) ServerLevel level){
        return RadiationCleanupData.cleaned(level,d,x,z)?0:original.call(d,x,z,seconds);
    }
    @WrapOperation(method="tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/List;Lua/zentix/incoming/nuclear/radiation/RadiationTicker$Clocks;)V",
        at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/radiation/MobFallout;exposure(Lua/zentix/incoming/nuclear/Detonation;DDDD)D"),require=1)
    private static double reforged$exposure(Detonation d,double x,double z,double before,double now,Operation<Double> original,@Local(argsOnly=true) ServerLevel level){
        return RadiationCleanupData.cleaned(level,d,x,z)?0:original.call(d,x,z,before,now);
    }
    @WrapOperation(method="tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/List;Lua/zentix/incoming/nuclear/radiation/RadiationTicker$Clocks;)V",
        at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/Detonation;blackRainAt(DDD)Z"),require=1)
    private static boolean reforged$rain(Detonation d,double x,double z,double seconds,Operation<Boolean> original,@Local(argsOnly=true) ServerLevel level){
        return !RadiationCleanupData.cleaned(level,d,x,z)&&original.call(d,x,z,seconds);
    }
}
