package reforged.hand.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.*;
import reforged.hand.HandCurve;

@Mixin(ModelPart.Cube.class)
abstract class SleeveMixin {
    @Shadow @Final public float minY;
    @Shadow @Final public float maxY;
    @Unique private HandCurve.Mesh reforged$skin;
    @WrapMethod(method="compile")
    private void curved(PoseStack.Pose pose,VertexConsumer sink,int light,int overlay,int color,Operation<Void> original){
        var curve=HandCurve.drawing;
        if(curve==null || Math.abs(maxY-minY-12)>.01f){original.call(pose,sink,light,overlay,color);return;}
        if(reforged$skin==null){
            var mesh=new HandCurve.Mesh();
            original.call(new PoseStack().last(),mesh,light,overlay,color);
            reforged$skin=mesh;
        }
        curve.draw(reforged$skin,minY,pose,sink,light,overlay,color);
    }
}
