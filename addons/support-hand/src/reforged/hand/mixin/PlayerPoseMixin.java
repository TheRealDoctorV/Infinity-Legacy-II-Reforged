package reforged.hand.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import reforged.hand.PlayerSupportPose;

@Mixin(PlayerRenderer.class)
abstract class PlayerPoseMixin {
    @WrapMethod(method="render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void scope(AbstractClientPlayer player,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,Operation<Void> original){
        var previous=PlayerSupportPose.drawing;
        var current=PlayerSupportPose.begin(player,((PlayerRenderer)(Object)this).getModel(),pose);
        PlayerSupportPose.drawing=current;
        try{original.call(player,yaw,partial,pose,buffers,light);}
        finally{if(current!=null)current.finish();PlayerSupportPose.drawing=previous;}
    }
}
