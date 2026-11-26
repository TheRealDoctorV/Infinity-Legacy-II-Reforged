package reforged.display.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import reforged.display.HeatCapture;

@Pseudo
@Mixin(targets="io.redspace.ironsspellbooks.entity.mobs.HumanoidRenderer",remap=false)
abstract class SpellbookHeatMixin {
    @ModifyArg(method="getRenderType(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/MultiBufferSource;F)Lnet/minecraft/client/renderer/RenderType;",
        at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/RenderType;entityCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;Z)Lnet/minecraft/client/renderer/RenderType;"),index=1)
    private boolean enableHeatMask(boolean outline, @Local(argsOnly=true) MultiBufferSource buffers) {
        return outline || buffers instanceof HeatCapture;
    }
}
