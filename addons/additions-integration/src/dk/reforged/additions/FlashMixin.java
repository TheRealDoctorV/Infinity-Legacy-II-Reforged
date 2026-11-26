package dk.reforged.additions;
import com.raiiiden.taczadditions.server.GunFireEventHandler;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=GunFireEventHandler.class,remap=false)
abstract class FlashMixin {
    @Shadow private static boolean isSilenced(ItemStack stack) { throw new AssertionError(); }
    @Inject(method="isMuzzleFlashBlacklisted",at=@At("HEAD"),cancellable=true)
    private static void skipExtraLight(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (!(stack.getItem() instanceof IGun gun)) return;
        ResourceLocation muzzle = gun.getAttachmentId(stack,AttachmentType.MUZZLE);
        if (com.tacz.guns.api.DefaultAssets.isEmptyAttachmentId(muzzle)) muzzle=gun.getBuiltInAttachmentId(stack,AttachmentType.MUZZLE);
        if (isSilenced(stack) || (muzzle != null && TimelessAPI.getCommonAttachmentIndex(muzzle)
                .map(index -> index.getData().hasFlashHider()).orElse(false))) result.setReturnValue(true);
    }
}
