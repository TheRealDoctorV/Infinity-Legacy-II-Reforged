package reforged.hand.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.vertex.*;
import com.tacz.guns.client.model.*;
import com.tacz.guns.client.model.functional.LeftHandRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import reforged.hand.*;

@Mixin(value=LeftHandRender.class,remap=false)
abstract class HandMixin {
    @Shadow @Final private BedrockAnimatedModel bedrockGunModel;
    @WrapMethod(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;)V")
    private void position(PoseStack pose,VertexConsumer sink,ItemDisplayContext ctx,int light,int overlay,MultiBufferSource buffers,Operation<Void> original){
        var previous=HandCurve.pending;
        HandCurve.pending=null;
        try{
            if(ctx.firstPerson() && bedrockGunModel instanceof BedrockGunModel gun && gun.getRenderHand())
                pose=HandPose.apply(pose,gun);
            original.call(pose,sink,ctx,light,overlay,buffers);
        }finally{HandCurve.pending=previous;}
    }
    @WrapOperation(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;)V",
        at=@At(value="INVOKE",target="Lcom/tacz/guns/client/model/BedrockAnimatedModel;delegateRender(Lcom/tacz/guns/client/model/IFunctionalRenderer;)V"))
    private void defer(BedrockAnimatedModel model,IFunctionalRenderer hand,Operation<Void> original){
        var curve=HandCurve.pending;
        IFunctionalRenderer scoped=(pose,sink,ctx,light,overlay)->{
            var previous=HandCurve.drawing;
            HandCurve.drawing=curve;
            try{hand.render(pose,sink,ctx,light,overlay);}finally{HandCurve.drawing=previous;}
        };
        original.call(model,scoped);
    }
}
