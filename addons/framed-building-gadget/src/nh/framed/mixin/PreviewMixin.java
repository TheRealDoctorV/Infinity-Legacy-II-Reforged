package nh.framed.mixin;

import nh.framed.*;

import com.direwolf20.buildinggadgets2.util.FakeRenderingWorld;
import com.direwolf20.buildinggadgets2.client.renderer.VBORenderer;
import com.direwolf20.buildinggadgets2.util.datatypes.StatePos;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.util.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import xfacthd.framedblocks.api.blueprint.BlueprintData;

@Mixin(value=VBORenderer.class, priority=900)
abstract class PreviewMixin {
    @Shadow private static FakeRenderingWorld fakeRenderingWorld;
    @Unique private static BlueprintData previousSample;

    @Inject(method="shouldUpdateRender", at=@At("HEAD"))
    private static void invalidateOnChange(Player player, ItemStack gadget, CallbackInfoReturnable<Boolean> result) {
        var sample = FramedBuilding.sample(gadget);
        if (!Objects.equals(previousSample,sample)) fakeRenderingWorld = null;
        previousSample = sample;
    }
    @Inject(method="generateRender", at=@At(value="FIELD",target="Lcom/direwolf20/buildinggadgets2/client/renderer/VBORenderer;fakeRenderingWorld:Lcom/direwolf20/buildinggadgets2/util/FakeRenderingWorld;", opcode=179, shift=At.Shift.AFTER))
    private static void begin(Level level, BlockPos pos, ItemStack gadget, float alpha, ArrayList<StatePos> states,
            Map<RenderType,VertexBuffer> buffers, CallbackInfo ci) {
        PreviewContext.world = fakeRenderingWorld;
        PreviewContext.sample = FramedBuilding.sample(gadget);
    }
    @Inject(method="generateRender", at=@At("RETURN"))
    private static void end(Level level, BlockPos pos, ItemStack gadget, float alpha, ArrayList<StatePos> states,
            Map<RenderType,VertexBuffer> buffers, CallbackInfo ci) {
        PreviewContext.sample = null;
        PreviewContext.world = null;
    }

    @Inject(method="isModelRender", at=@At("HEAD"), cancellable=true)
    private static void useBakedFrame(BlockState state, CallbackInfoReturnable<Boolean> result) {
        if (PreviewContext.sample != null && state.is(PreviewContext.sample.block())) result.setReturnValue(true);
    }
}
