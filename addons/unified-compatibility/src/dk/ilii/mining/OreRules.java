package dk.ilii.mining;

import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public final class OreRules {
    private static final Set<ResourceLocation> ORES = Set.of(
        id("allthemodium_ore"), id("allthemodium_slate_ore"),
        id("vibranium_ore"), id("other_vibranium_ore"), id("unobtainium_ore")
    );
    private static ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath("allthemodium", name); }
    public static boolean contains(BlockState state) { return ORES.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock())); }
    private OreRules() {}
}
