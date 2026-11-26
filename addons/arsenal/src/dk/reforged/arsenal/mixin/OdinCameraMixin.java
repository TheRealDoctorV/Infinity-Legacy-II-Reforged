package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.OdinCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.zentix.incoming.client.cam.ProjectileCamera;
import net.neoforged.neoforge.client.event.ViewportEvent;
@Mixin(value=ProjectileCamera.class,remap=false)
public abstract class OdinCameraMixin {
    @Inject(method="tick",at=@At("HEAD")) private static void reforged$before(CallbackInfo ci){OdinCamera.beforeNativeTick();}
    @Inject(method="tick",at=@At("RETURN")) private static void reforged$after(CallbackInfo ci){OdinCamera.afterNativeTick();}
    @Inject(method={"exit","reset"},at=@At("RETURN")) private static void reforged$exit(CallbackInfo ci){OdinCamera.clearShot();}
    @Inject(method="isFilming",at=@At("HEAD"),cancellable=true) private static void reforged$filming(CallbackInfoReturnable<Boolean> ci){if(OdinCamera.filming())ci.setReturnValue(true);}
    @Inject(method="render",at=@At("HEAD"),cancellable=true) private static void reforged$hideMap(CallbackInfo ci){if(OdinCamera.filming())ci.cancel();}
    @Inject(method="fov",at=@At("HEAD"),cancellable=true) private static void reforged$fov(ViewportEvent.ComputeFov event,CallbackInfo ci){if(OdinCamera.filming()){event.setFOV(55);ci.cancel();}}
}
