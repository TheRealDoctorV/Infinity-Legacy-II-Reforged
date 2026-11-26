package reforged.builder.mixin;

import igentuman.mbtool.client.render.FakeStructureLevel;
import igentuman.mbtool.client.render.StructureMesh;
import it.zerono.mods.extremereactors.gamecontent.multiblock.common.client.model.data.ModelTransformers;
import it.zerono.mods.extremereactors.gamecontent.multiblock.reactor.client.ClientFuelRodsLayout;
import it.zerono.mods.extremereactors.gamecontent.multiblock.reactor.client.model.ReactorFuelRodModelData;
import it.zerono.mods.zerocore.lib.block.BlockFacings;
import it.zerono.mods.zerocore.lib.block.multiblock.MultiblockPartBlock;
import it.zerono.mods.zerocore.lib.client.model.data.multiblock.CuboidPartVariantsModelData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import reforged.builder.PreviewPorts;

@Mixin(value = StructureMesh.class, remap = false)
abstract class ControllerPreviewMixin implements PreviewPorts {
    @Unique private BoundingBox reforged$bounds;
    @Unique private BlockPos reforged$outlet;
    @Unique private Boolean reforged$hasGlass;
    @Unique private static final ModelData HIDDEN_ROD = new ClientFuelRodsLayout(Direction.UP, 1).getFuelRodModelData(0, true);

    @Override
    public void setOutlet(BlockPos outlet) {
        reforged$outlet = outlet;
        reforged$bounds = null;
        reforged$hasGlass = null;
    }

    @Unique
    private ModelData reforged$fuelRod(FakeStructureLevel preview, BlockPos pos) {
        if (reforged$hasGlass == null) {
            reforged$hasGlass = preview.getBlocks().values().stream().map(s -> BuiltInRegistries.BLOCK.getKey(s.getBlock()))
                .anyMatch(id -> id.getNamespace().equals("bigreactors") && id.getPath().endsWith("reactorglass"));
        }
        if (!reforged$hasGlass) return ReactorFuelRodModelData.DEFAULT;
        var renderer = Minecraft.getInstance().getBlockRenderer();
        var random = RandomSource.create(0);
        for (var dir : Direction.Plane.HORIZONTAL) {
            var neighbor = preview.getBlockState(pos.relative(dir));
            if (neighbor.isAir() || !renderer.getBlockModel(neighbor).getRenderTypes(neighbor, random, ModelData.EMPTY).contains(RenderType.solid())) {
                return ReactorFuelRodModelData.DEFAULT;
            }
        }
        return HIDDEN_ROD;
    }

    @Unique
    private static int reforged$variant(String name, FakeStructureLevel preview, BlockPos pos, BlockState state, BlockFacings faces, boolean output) {
        if (name.endsWith("casing")) return ModelTransformers.getCasingVariantIndexFrom(faces);
        if (name.endsWith("glass")) {
            var joined = BlockFacings.NONE;
            for (var dir : Direction.values()) {
                if (preview.getBlockState(pos.relative(dir)).is(state.getBlock())) joined = joined.set(dir, true);
            }
            return joined.toProperty().ordinal();
        }
        if (name.endsWith("controller") || name.contains("turbinefluidport")) return 2;
        if (name.endsWith("solidaccessport")) return output ? 0 : 2;
        if (name.startsWith("energizerpowerport") || name.endsWith("computerport") || name.endsWith("chargingport")) return 1;
        return 0;
    }

    @Redirect(method = "rebuild", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getModelData(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/neoforged/neoforge/client/model/data/ModelData;)Lnet/neoforged/neoforge/client/model/data/ModelData;"))
    private ModelData reforged$assembledPart(BakedModel model, BlockAndTintGetter view, BlockPos pos, BlockState state, ModelData data) {
        if (state.getBlock() instanceof MultiblockPartBlock<?, ?> part && view instanceof FakeStructureLevel preview) {
            var id = BuiltInRegistries.BLOCK.getKey(part);
            if (id.getNamespace().equals("bigreactors")) {
                String name = id.getPath();
                if (name.endsWith("fuelrod")) return reforged$fuelRod(preview, pos);
                // The assembled turbine animates its rotor with a block entity renderer. Keep its placement model visible.
                if (name.endsWith("rotorshaft") || name.endsWith("rotorblade")) return model.getModelData(view, pos, state, data);
                if (reforged$bounds == null) reforged$bounds = BoundingBox.encapsulatingPositions(preview.getBlocks().keySet()).orElseThrow();
                var b = reforged$bounds;
                var faces = BlockFacings.from(pos.getY() == b.minY(), pos.getY() == b.maxY(),
                        pos.getZ() == b.minZ(), pos.getZ() == b.maxZ(), pos.getX() == b.minX(), pos.getX() == b.maxX());
                int variant = reforged$variant(name, preview, pos, state, faces, pos.equals(reforged$outlet));
                data = CuboidPartVariantsModelData.from(part.getPartType().getByteHashCode(), variant, faces);
            }
        }
        return model.getModelData(view, pos, state, data);
    }
}
