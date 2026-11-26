package dk.reforged.salvage;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;

public final class SalvageBenchBlock extends HorizontalDirectionalBlock {
    private static final MapCodec<SalvageBenchBlock> CODEC = simpleCodec(SalvageBenchBlock::new);
    private static final VoxelShape DESK = Block.box(0, 0, 0.5, 16, 14, 15.5);
    private static final VoxelShape BOARD = Shapes.or(Block.box(0, 0, 13.4, 16, 9.5, 15.5),
            Block.box(0, 9.5, 11.7, 16, 11, 15.5),
            Block.box(.27, 0, 1.7, 6.53, 3, 3.5), Block.box(.27, 0, 5.95, 6.53, 3, 7.75),
            Block.box(2.25, 0, 3.5, 4.65, .8, 5.95), Block.box(.38, .32, .32, 6.36, 1.43, 1.7));
    private static final VoxelShape WORKTOP = Shapes.or(DESK, Block.box(.4, 14, 2.15, 6.4, 16, 8.75),
            Block.box(0, 14, 13.4, 16, 16, 15.5));
    private static final VoxelShape[] TOP = rotations(BOARD), BASE = rotations(WORKTOP);

    SalvageBenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
    }

    private static VoxelShape[] rotations(VoxelShape north) {
        VoxelShape[] shapes = new VoxelShape[4];
        VoxelShape current = north;
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            shapes[direction.get2DDataValue()] = current;
            VoxelShape next = Shapes.empty();
            for (var box : current.toAabbs())
                next = Shapes.or(next, Shapes.box(1-box.maxZ, box.minY, box.minX, 1-box.minZ, box.maxY, box.maxX));
            current = next;
        }
        return shapes;
    }

    @Override protected MapCodec<SalvageBenchBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DOUBLE_BLOCK_HALF);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (upper(state) ? TOP : BASE)[state.getValue(FACING).get2DDataValue()];
    }
    private static boolean upper(BlockState state) { return state.getValue(DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER; }

    private void fitBoard(Level level, BlockPos base, BlockState state) {
        BlockPos above = base.above();
        var board = state.setValue(DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
        if (!level.isClientSide && !level.isOutsideBuildHeight(above) && level.isEmptyBlock(above)
                && level.isUnobstructed(board, above, CollisionContext.empty())) level.setBlockAndUpdate(above, board);
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity who, ItemStack stack) {
        if (!upper(state)) fitBoard(level,pos,state);
    }
    @Override protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (upper(state) && direction == Direction.DOWN) {
            if (!neighbor.is(this) || upper(neighbor)) return Blocks.AIR.defaultBlockState();
            return state.setValue(FACING, neighbor.getValue(FACING));
        }
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && upper(state)) {
            var below = level.getBlockState(pos.below());
            if (below.is(this) && !upper(below)) level.destroyBlock(pos.below(), !player.isCreative(), player);
        }
        return super.playerWillDestroy(level,pos,state,player);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            var base = upper(state) ? pos.below() : pos;
            var lower = level.getBlockState(base);
            if (!lower.is(this) || upper(lower)) return InteractionResult.PASS;
            // Existing desks gain the toolboard when first used if the space above is available.
            if (!upper(state)) fitBoard(level,base,lower);
            player.openMenu(new SimpleMenuProvider((id,inv,who) ->
                    new SalvageMenu(id,inv,ContainerLevelAccess.create(level,base)),
                    Component.translatable("block.field_salvage.salvage_bench")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
