package dk.reforged.additions;

import com.raiiiden.taczadditions.client.LaserDotHandler;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.util.LaserColorUtil;
import dk.reforged.MountedLaser;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LaserDotHandler.class, remap = false)
abstract class MountedLaserColorMixin {
    @Inject(method = "getLaserColor", at = @At("HEAD"), cancellable = true)
    private static void useEmitterColor(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(stack.getItem() instanceof IGun gun) || gun.hasCustomLaserColor(stack)) return;
        var emitter = MountedLaser.find(level.registryAccess(), stack);
        if (emitter.isEmpty() || !gun.getAttachment(level.registryAccess(), stack, AttachmentType.LASER).isEmpty()
                || !gun.getBuiltinAttachment(stack, AttachmentType.LASER).isEmpty()) return;
        var part = (IAttachment) emitter.getItem();
        // The Classics Reborn beam is baked into a blue texture.
        int color = !part.hasCustomLaserColor(emitter) && part.getAttachmentId(emitter).toString().equals("classicr:sight_canted_laser")
                ? 0x3d62ea : LaserColorUtil.getLaserColor(emitter);
        result.setReturnValue(color);
    }
}
