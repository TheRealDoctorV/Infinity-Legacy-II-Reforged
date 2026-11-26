package nh.framed.mixin;

import nh.framed.*;

import java.util.*;
import com.direwolf20.buildinggadgets2.util.*;
import com.direwolf20.buildinggadgets2.util.datatypes.StatePos;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(BuildingUtils.class)
abstract class PlanCostMixin {
    @Redirect(method="build", at=@At(value="INVOKE",target="Lcom/direwolf20/buildinggadgets2/util/GadgetUtils;getDropsForBlockState(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Ljava/util/List;"))
    private static List<ItemStack> planCost(ServerLevel level, BlockPos pos, BlockState state, Player player,
            Level world, Player builder, ArrayList<StatePos> plan, BlockPos origin, ItemStack gadget, boolean needItems) {
        return FramedBuilding.cost(GadgetUtils.getDropsForBlockState(level,pos,state,player), gadget, state);
    }
}
