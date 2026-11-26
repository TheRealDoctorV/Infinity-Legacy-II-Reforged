package dk.reforged.jeicleanup;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** Presentation-only correction after Mystical Customization's late tier assignment. */
@EventBusSubscriber(modid = "reforged_jei_cleanup", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CropSeedOrdering {
    private static final ResourceLocation TAB = ResourceLocation.parse("mysticalagriculture:creative_tab");
    private CropSeedOrdering() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onContents(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().location().equals(TAB)) return;
        moveCustomSeeds(event, List.copyOf(event.getParentEntries()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        moveCustomSeeds(event, List.copyOf(event.getSearchEntries()), CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
    }

    private static boolean isMaSeed(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("mysticalagriculture") && id.getPath().endsWith("_seeds");
    }

    private static boolean isCustomSeed(ItemStack stack) {
        return isMaSeed(stack) && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("il2_");
    }

    private static void moveCustomSeeds(BuildCreativeModeTabContentsEvent event, List<ItemStack> entries,
            CreativeModeTab.TabVisibility visibility) {
        var custom = entries.stream().filter(CropSeedOrdering::isCustomSeed).toList();
        var nativeSeeds = entries.stream().filter(CropSeedOrdering::isMaSeed)
                .filter(stack -> !isCustomSeed(stack)).toList();
        if (custom.isEmpty() || nativeSeeds.isEmpty()) return;
        var anchor = nativeSeeds.getLast();
        // Preserve every existing entry and both groups' internal order.
        for (var seed : custom) event.remove(seed, visibility);
        for (var seed : custom) {
            event.insertAfter(anchor, seed, visibility);
            anchor = seed;
        }
    }
}
