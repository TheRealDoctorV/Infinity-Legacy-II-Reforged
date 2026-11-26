package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.GeoCorpseMesh;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.raiiiden.ragdollified.client.EntityRenderCaptureHandler",remap=false)
public abstract class GeoPrepareMixin {
    @Inject(method="captureRenderState(Lnet/minecraft/world/entity/LivingEntity;)V",at=@At("HEAD"))
    private static void ilii$captureOnRenderThread(LivingEntity entity,CallbackInfo ci) {GeoCorpseMesh.prepare(entity);}
}
