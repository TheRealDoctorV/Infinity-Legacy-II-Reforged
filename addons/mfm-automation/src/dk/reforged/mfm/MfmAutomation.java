package dk.reforged.mfm;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.*;

@Mod(MfmAutomation.ID)
public final class MfmAutomation {
    public static final String ID = "reforged_mfm";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    public static final DeferredBlock<FoamExtractorBlock> EXTRACTOR = BLOCKS.register("foam_extractor", () ->
        new FoamExtractorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .strength(4.0F, 6.0F).pushReaction(PushReaction.BLOCK)));
    public static final DeferredItem<?> EXTRACTOR_ITEM = ITEMS.registerSimpleBlockItem(EXTRACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoamExtractorBlockEntity>> EXTRACTOR_ENTITY =
        ENTITIES.register("foam_extractor", () -> BlockEntityType.Builder.of(FoamExtractorBlockEntity::new, EXTRACTOR.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<FoamExtractorMenu>> EXTRACTOR_MENU = MENUS.register("foam_extractor", () ->
        new MenuType<>(FoamExtractorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredBlock<AmanitaControllerBlock> INFUSION = BLOCKS.register("amanita_infusion_controller", () ->
        new AmanitaControllerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
            .strength(3.5F).pushReaction(PushReaction.BLOCK)));
    public static final DeferredItem<?> INFUSION_ITEM = ITEMS.registerSimpleBlockItem(INFUSION);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmanitaControllerBlockEntity>> INFUSION_ENTITY =
        ENTITIES.register("amanita_infusion_controller", () -> BlockEntityType.Builder.of(AmanitaControllerBlockEntity::new, INFUSION.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<AmanitaControllerMenu>> INFUSION_MENU = MENUS.register("amanita_infusion_controller", () ->
        new MenuType<>(AmanitaControllerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public MfmAutomation(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener(this::registerCapabilities);
        bus.addListener(this::creative);
    }
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EXTRACTOR_ENTITY.get(), (entity, side) -> entity.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INFUSION_ENTITY.get(), (entity, side) -> entity.automation());
    }
    private void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("functional_blocks"))) {
            event.accept(EXTRACTOR_ITEM.get());
            event.accept(INFUSION_ITEM.get());
        }
    }
}
