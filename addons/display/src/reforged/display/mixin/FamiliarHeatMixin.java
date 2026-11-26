package reforged.display.mixin;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import reforged.display.ThermalBody;
import stepsword.mahoutsukai.entity.FamiliarEntity;
@Pseudo
@Mixin(targets="stepsword.mahoutsukai.render.entity.familiar.RenderFamiliarEntity",remap=false)
abstract class FamiliarHeatMixin {
    @ModifyArg(method="render(Lstepsword/mahoutsukai/entity/FamiliarEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at=@At(value="INVOKE",target="Lstepsword/mahoutsukai/render/entity/familiar/ModelFamiliar;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIFFFF)V"),index=1)
    private MultiBufferSource includeBody(MultiBufferSource source,@Local(argsOnly=true) FamiliarEntity familiar){
        return ThermalBody.include(source,familiar);
    }
}
