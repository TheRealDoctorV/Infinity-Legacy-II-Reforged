package dk.reforged.arsenal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Local blast resistance for obsidian and PNC's compressed building family. */
final class BlastMaterials {
    static float resistance(float original,BlockGetter level,BlockPos pos,BlockState state){
        if(original<=12||state.getDestroySpeed(level,pos)<0)return original;
        if(state.is(Blocks.OBSIDIAN))return 12;
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if(!id.getNamespace().equals("pneumaticcraft"))return original;
        // Explicit building parts: reinforced blocks, machinery and other compressed
        // materials keep their own resistance. Never modify the registered blocks.
        return switch(id.getPath()){
            case "compressed_stone", "compressed_stone_slab", "compressed_bricks",
                 "compressed_brick_slab", "compressed_brick_tile", "compressed_brick_pillar",
                 "compressed_brick_stairs", "compressed_brick_wall" -> 12;
            default -> original;
        };
    }
}
