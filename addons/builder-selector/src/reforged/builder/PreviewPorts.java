package reforged.builder;

import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.core.BlockPos;

public interface PreviewPorts {
    void setOutlet(BlockPos pos);

    static BlockPos outlet(MultiblockStructure shape, int rotation) {
        String key = shape.getName();
        if (!"mbtool.structure.reinforced_extreme_reactor".equals(key) &&
                !(key != null && key.startsWith("mbtool.structure.zz_reforged_") &&
                (key.endsWith("_max_power") || key.endsWith("_max_cyanite")))) return null;
        return switch (rotation) {
            case 1 -> new BlockPos(shape.getDepth() - 1, 2, 2);
            case 2 -> new BlockPos(shape.getWidth() - 3, 2, shape.getDepth() - 1);
            case 3 -> new BlockPos(0, 2, shape.getWidth() - 3);
            default -> new BlockPos(2, 2, 0);
        };
    }
}
