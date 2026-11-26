package dk.reforged.backpackammo.mixin;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import dk.reforged.backpackammo.BackpackAmmo;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.capabilities.EntityCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GunAnimationStateContext.class, remap = false)
public class AnimationAmmoMixin {
    @Redirect(method = "lambda$hasAmmoToConsume$8", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getCapability(Lnet/neoforged/neoforge/capabilities/EntityCapability;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object reforged$ammo(Entity player, EntityCapability<?, ?> capability, Object context) {
        return BackpackAmmo.capability(player, capability, context);
    }
}
