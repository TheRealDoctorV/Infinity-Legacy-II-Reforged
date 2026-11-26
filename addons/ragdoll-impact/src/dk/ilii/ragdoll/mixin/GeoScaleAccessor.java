package dk.ilii.ragdoll.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
@Mixin(value=GeoEntityRenderer.class, remap=false)
public interface GeoScaleAccessor {
    @Accessor("scaleWidth") float ilii$widthScale();
    @Accessor("scaleHeight") float ilii$heightScale();
}
