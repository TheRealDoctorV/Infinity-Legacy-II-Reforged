package dk.ilii.chestaccess.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
    "net.minecraft.world.level.block.ChestBlock",
    "net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock"
}, remap = false)
public abstract class ChestObstructionMixin {
    @Inject(
        method = "isBlockedChestByBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z",
        at = @At("HEAD"), cancellable = true, require = 1, remap = false
    )
    private static void ilii$allowBlockAbove(CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(false);
    }
}
