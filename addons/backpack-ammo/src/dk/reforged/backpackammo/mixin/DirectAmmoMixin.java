package dk.reforged.backpackammo.mixin;
import com.tacz.guns.entity.shooter.LivingEntityShoot;
import dk.reforged.backpackammo.BackpackAmmo;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.capabilities.EntityCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = LivingEntityShoot.class, remap = false)
public class DirectAmmoMixin {
    @Redirect(method = "consumeAmmoFromPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getCapability(Lnet/neoforged/neoforge/capabilities/EntityCapability;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object reforged$ammo(LivingEntity player, EntityCapability<?, ?> capability, Object context) {
        return BackpackAmmo.capability(player, capability, context);
    }
}
