package dk.ilii.mining.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
    "com.thevortex.allthemodium.blocks.Allthemodium_Ore",
    "com.thevortex.allthemodium.blocks.Vibranium_Ore",
    "com.thevortex.allthemodium.blocks.Unobtainium_Ore"
}, remap = false)
public abstract class OreMiningMixin {
    // Preserve blast resistance and the original hand-mining/tool-tier calculation.
    // A positive hardness lets Ultimine and quarry searches consider these ores.
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"), index = 0, require = 1)
    private static float ilii$mineableHardness(float original) { return original < 0 ? 50.0F : original; }

    @Inject(method = "canEntityDestroy", at = @At("HEAD"), cancellable = true, require = 1)
    private void ilii$allowMiningMachines(BlockState state, BlockGetter level, BlockPos pos, Entity entity, CallbackInfoReturnable<Boolean> result) {
        if (entity instanceof FakePlayer) result.setReturnValue(true);
    }
}
