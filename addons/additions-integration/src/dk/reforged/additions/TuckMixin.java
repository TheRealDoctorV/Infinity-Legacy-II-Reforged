package dk.reforged.additions;
import com.raiiiden.taczadditions.client.GunTuckHandler;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=GunTuckHandler.class,remap=false)
abstract class TuckMixin {
    @Shadow public static float tuckProgress;
    @Inject(method="update",at=@At("HEAD"),cancellable=true)
    private static void hipOnly(float target,float delta,CallbackInfo ci) {
        var player=Minecraft.getInstance().player;
        if (player!=null && IClientPlayerGunOperator.fromLocalPlayer(player).isAim()) {
            tuckProgress=0;
            ci.cancel();
        }
    }
}
