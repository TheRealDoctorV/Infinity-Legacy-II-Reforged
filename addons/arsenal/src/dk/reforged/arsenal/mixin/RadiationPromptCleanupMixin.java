package dk.reforged.arsenal.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dk.reforged.arsenal.radiation.RadiationCleanupData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ua.zentix.incoming.nuclear.Detonation;
import ua.zentix.incoming.nuclear.NuclearWarhead;

@Mixin(value=NuclearWarhead.class,remap=false)
public abstract class RadiationPromptCleanupMixin {
    @ModifyExpressionValue(method="expose(Lnet/minecraft/server/level/ServerLevel;Lua/zentix/incoming/nuclear/Detonation;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;Z)Z",
        at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/model/PromptRadiationModel;doseRem(DD)D"),require=1)
    private static double reforged$latePrompt(double dose,@Local(argsOnly=true) ServerLevel level,@Local(argsOnly=true) Detonation d,@Local(argsOnly=true) LivingEntity entity){
        return RadiationCleanupData.cleaned(level,d,entity.getX(),entity.getZ())?0:dose;
    }
}
