package dk.reforged.salvage;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.*;

@Mod(SalvageMod.ID)
public final class SalvageMod {
    public static final String ID = "field_salvage";
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    static final DeferredBlock<SalvageBenchBlock> BENCH = BLOCKS.register("salvage_bench", () ->
        new SalvageBenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMITHING_TABLE).noOcclusion()
            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    static final DeferredItem<?> BENCH_ITEM = ITEMS.registerSimpleBlockItem(BENCH);
    static final DeferredHolder<MenuType<?>, MenuType<SalvageMenu>> MENU = MENUS.register("salvage_bench",
        () -> new MenuType<>(SalvageMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public SalvageMod(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
        bus.addListener(this::addCreativeItem);
    }

    private void addCreativeItem(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("functional_blocks"))) event.accept(BENCH_ITEM.get());
    }
}
