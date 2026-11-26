package nh.framed.mixin;

import nh.framed.*;

import com.github.copilot.framedbg2support.client.FramedPreviewDataClient;
import com.direwolf20.buildinggadgets2.util.FakeRenderingWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;

@Mixin(FakeRenderingWorld.class)
abstract class PreviewWorldMixin {
    @Inject(method="getBlockStateWithoutReal", at=@At("RETURN"))
    private void supplyModelData(BlockPos pos, CallbackInfoReturnable<BlockState> result) {
        var world = (FakeRenderingWorld)(Object)this;
        var sample = PreviewContext.sample;
        if (sample == null || world != PreviewContext.world || !result.getReturnValue().is(sample.block())) return;
        if (world.getBlockEntity(pos) instanceof FramedBlockEntity frame) {
            frame.applyBlueprintData(sample);
            FramedPreviewDataClient.storePreviewBlockEntity(pos, frame);
        }
    }
}
