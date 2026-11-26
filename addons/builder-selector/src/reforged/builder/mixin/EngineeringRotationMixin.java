package reforged.builder.mixin;

import igentuman.mbtool.util.MultiblockBuilder;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=MultiblockBuilder.class, remap=false)
abstract class EngineeringRotationMixin {
    @Shadow private static BlockState rotateBlockState(BlockState state, int turns) { throw new AssertionError(); }

    @Redirect(method="buildMultiblock", at=@At(value="INVOKE", target="Ligentuman/mbtool/util/MultiblockBuilder;rotateBlockState(Lnet/minecraft/world/level/block/state/BlockState;I)Lnet/minecraft/world/level/block/state/BlockState;"), require=2)
    private static BlockState reforged$rotateEngineering(BlockState state, int turns, Level level, Player player,
            ItemStack tool, MultiblockStructure shape, BlockPos origin, int rotation) {
        if (turns == 0 || shape.getName() == null || !shape.getName().startsWith("mbtool.structure.ie_")) return rotateBlockState(state, turns);
        var transform = switch (turns) {
            case 1 -> Rotation.CLOCKWISE_90;
            case 2 -> Rotation.CLOCKWISE_180;
            case 3 -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
        // TemplateMultiblock compares the native rotated state for every component.
        return state.rotate(transform);
    }
}

