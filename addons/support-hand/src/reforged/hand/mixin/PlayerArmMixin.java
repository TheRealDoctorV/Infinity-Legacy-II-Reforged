package reforged.hand.mixin;
import java.util.List;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.*;
import reforged.hand.*;

@Mixin(ModelPart.class)
abstract class PlayerArmMixin {
    @Shadow @Final private List<ModelPart.Cube> cubes;
    @WrapMethod(method="compile")
    private void supportArm(PoseStack.Pose pose, VertexConsumer vertices,int light,int overlay,int color,Operation<Void> next){
        var player=PlayerSupportPose.drawing; var part=(ModelPart)(Object)this;
        if(player==null || cubes.isEmpty() || (part!=player.model.leftArm && part!=player.model.leftSleeve && part!=player.armorArm)){
            next.call(pose,vertices,light,overlay,color);return;
        }
        var before=HandCurve.drawing;
        HandCurve.drawing=player.arm(part,pose,cubes.get(0));
        try{next.call(pose,vertices,light,overlay,color);}finally{HandCurve.drawing=before;}
    }
}
