package dk.ilii.compat;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** Resolves actual synchronized BLOCK tags: Digital Miner's tag filter tests blocks. */
public final class MinerTagResolver {
    private MinerTagResolver() {}
    public static List<String> tags(ItemStack stack) {
        if (stack.isEmpty()) return List.of();
        Set<String> result = new HashSet<>();
        if (stack.getItem() instanceof BlockItem item) {
            item.getBlock().defaultBlockState().getTags().forEach(tag -> result.add(tag.location().toString()));
        } else {
            // Raw ores/ingots are convenient starting points, but item tags themselves
            // are not usable as miner block filters. Only offer a real, populated ore tag.
            stack.getTags().forEach(tag -> {
                ResourceLocation id = tag.location();
                if (!id.getNamespace().equals("c")) return;
                for (String prefix : List.of("raw_materials/", "ingots/", "nuggets/", "gems/", "dusts/")) {
                    if (!id.getPath().startsWith(prefix)) continue;
                    ResourceLocation ore = ResourceLocation.fromNamespaceAndPath("c", "ores/" + id.getPath().substring(prefix.length()));
                    if (BuiltInRegistries.BLOCK.getTag(TagKey.create(Registries.BLOCK, ore)).filter(set -> set.size() > 0).isPresent()) result.add(ore.toString());
                }
            });
        }
        // A miner picker is not a registry inspector: omit harvest requirements,
        // blacklists and broad all-ore tags. Prefer the material-specific group.
        List<String> ores = result.stream().filter(s -> s.startsWith("c:ores/") && !s.startsWith("c:ores/rate_")).sorted().toList();
        if (!ores.isEmpty()) return ores;
        List<String> storage = result.stream().filter(s -> s.startsWith("c:storage_blocks/")).sorted().toList();
        if (!storage.isEmpty()) return storage;
        return result.stream().filter(s -> Set.of("c:stones", "c:cobblestones", "c:sands", "c:gravels",
            "minecraft:logs", "minecraft:planks", "minecraft:leaves", "minecraft:wool").contains(s)).sorted().toList();
    }
    public static String modId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
    }
}
