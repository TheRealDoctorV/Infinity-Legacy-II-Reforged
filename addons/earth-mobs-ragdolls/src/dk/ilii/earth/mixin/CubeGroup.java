package dk.ilii.earth.mixin;

import dk.ilii.earth.EarthMesh;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ModelPart.Cube.class,remap=false)
public abstract class CubeGroup {
    @Inject(method="compile",at=@At("HEAD"))
    private void earth$begin(CallbackInfo ci) {EarthMesh.beginCube();}
    @Inject(method="compile",at=@At("RETURN"))
    private void earth$end(CallbackInfo ci) {EarthMesh.endCube();}
}
