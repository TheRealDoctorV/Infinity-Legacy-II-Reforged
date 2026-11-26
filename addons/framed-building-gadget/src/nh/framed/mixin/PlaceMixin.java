package nh.framed.mixin;

import nh.framed.*;

import java.util.List;
import com.direwolf20.buildinggadgets2.common.blockentities.RenderBlockBE;
import com.direwolf20.buildinggadgets2.common.events.*;
import com.direwolf20.buildinggadgets2.util.GadgetUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import xfacthd.framedblocks.api.blueprint.BlueprintData;

@Mixin(ServerTickHandler.class)
abstract class PlaceMixin {
    @Redirect(method="build", at=@At(value="INVOKE",target="Lcom/direwolf20/buildinggadgets2/util/GadgetUtils;getDropsForBlockState(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Ljava/util/List;"))
    private static List<ItemStack> placementCost(ServerLevel level, BlockPos pos, BlockState state, Player player,
            ServerBuildList job, Player builder) {
        return FramedBuilding.cost(GadgetUtils.getDropsForBlockState(level,pos,state,player),job.gadget,state);
    }

    @Redirect(method="build", at=@At(value="INVOKE",target="Lcom/direwolf20/buildinggadgets2/common/blockentities/RenderBlockBE;setRenderData(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;B)V"))
    private static void applyAfterAnimation(RenderBlockBE animation, BlockState from, BlockState to, byte renderType,
            ServerBuildList job, Player player) {
        animation.setRenderData(from,to,renderType);
        var sample = FramedBuilding.sample(job.gadget);
        if (sample == null || !to.is(sample.block())) return;
        // Store the sample on the animation block so it survives a chunk save.
        var tag = new CompoundTag();
        var ops = job.level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        tag.put("framedbg2support_blueprint", BlueprintData.CODEC.encodeStart(ops,sample).getOrThrow());
        animation.setBlockEntityData(tag);
        animation.setChanged();
    }
}
