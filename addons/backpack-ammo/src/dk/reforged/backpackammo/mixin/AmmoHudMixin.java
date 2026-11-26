package dk.reforged.backpackammo.mixin;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import dk.reforged.backpackammo.AmmoSnapshot;
import dk.reforged.backpackammo.BackpackAmmo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientAmmoCount.class, remap = false)
public class AmmoHudMixin {
    @Inject(method = "get", at = @At("RETURN"), cancellable = true)
    private static void reforged$count(LocalPlayer player, ItemStack stack, IGun gun, CallbackInfoReturnable<Integer> cir) {
        if (player.isCreative() || gun.useDummyAmmo(stack)) return;
        cir.setReturnValue(Math.min(BackpackAmmo.DISPLAY_LIMIT, cir.getReturnValueI() + AmmoSnapshot.countFor(player, stack)));
    }
}
