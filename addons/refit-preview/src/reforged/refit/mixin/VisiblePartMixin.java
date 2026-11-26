package reforged.refit.mixin;
import com.mojang.blaze3d.vertex.*;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import reforged.refit.PreviewFrame;
@Mixin(value=BedrockPart.class,remap=false)
abstract class VisiblePartMixin {
    @Inject(method="compile",at=@At("HEAD"))
    private void record(PoseStack.Pose pose,VertexConsumer sink,int light,int overlay,float r,float g,float b,float a,CallbackInfo ci){
        if(PreviewFrame.isSampling())PreviewFrame.capture((BedrockPart)(Object)this,pose);
    }
}
