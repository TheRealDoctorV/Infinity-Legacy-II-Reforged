package dk.reforged.mfm;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;

public final class AmanitaControllerBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BlockStateProperties.LIT;
    private static final MapCodec<AmanitaControllerBlock> CODEC = simpleCodec(AmanitaControllerBlock::new);
    public AmanitaControllerBlock(Properties properties) {
        super(properties); registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }
    @Override protected MapCodec<AmanitaControllerBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) { builder.add(ACTIVE); }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new AmanitaControllerBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, MfmAutomation.INFUSION_ENTITY.get(), AmanitaControllerBlockEntity::serverTick);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AmanitaControllerBlockEntity controller) {
            if (!controller.isCommissioned() || player.isShiftKeyDown()) {
                controller.commission(player);
                player.displayClientMessage(Component.translatable("reforged_mfm.infusion_status." + controller.status()), true);
            }
            player.openMenu(controller);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!oldState.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof AmanitaControllerBlockEntity controller) {
            controller.dropContents(); level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(oldState, level, pos, newState, moved);
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("reforged_mfm.infusion_tooltip.place").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("reforged_mfm.infusion_tooltip.commission").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("reforged_mfm.infusion_tooltip.automation").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("reforged_mfm.infusion_tooltip.essentia").withStyle(ChatFormatting.AQUA));
    }
}
