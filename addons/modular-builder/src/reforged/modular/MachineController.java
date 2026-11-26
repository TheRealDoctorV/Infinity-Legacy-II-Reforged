package reforged.modular;
import es.degrassi.mmreborn.common.item.ControllerItem;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class MachineController {
    public static final ThreadLocal<ItemStack> BUILD = new ThreadLocal<>();
    private static final String PREFIX = "mbtool.structure.zzz_mmr_";
    private MachineController() {}
    public static ItemStack forShape(MultiblockStructure shape) {
        if (shape.getId() == null || !shape.getId().getNamespace().equals("modular_machinery_reborn")) return null;
        var name = shape.getName();
        if (!name.startsWith(PREFIX)) return null;
        return ControllerItem.makeMachineItem(ResourceLocation.fromNamespaceAndPath("mmr", name.substring(PREFIX.length())));
    }
    public static ItemStack typedStack(ItemStack original) {
        var expected = BUILD.get();
        return expected != null && original.is(expected.getItem()) ? expected.copyWithCount(original.getCount()) : original;
    }
}
