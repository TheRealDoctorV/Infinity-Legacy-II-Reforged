package reforged.builder;

import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.*;

public final class Owners {
    public static final String ALL = "*", FAMILY = "mekanism+";
    private static final Set<String> MEK = Set.of("mekanism", "mekanismgenerators", "evolvedmekanism",
        "morethermalevaporation", "mekanism_extras", "bfr");
    private static final Properties OWNERS = new Properties();
    static {
        try (var in = Owners.class.getResourceAsStream("/reforged-blueprint-owners.properties")) {
            OWNERS.load(Objects.requireNonNull(in));
        } catch (java.io.IOException ex) { throw new ExceptionInInitializerError(ex); }
    }
    private Owners() {}
    public static String owner(MultiblockStructure shape) {
        String key = shape.getName().replaceFirst("^mbtool\\.structure\\.", "");
        String owner = OWNERS.getProperty(key);
        if (owner != null) return owner;
        String namespace = shape.getId() == null ? "" : shape.getId().getNamespace();
        if (!namespace.equals("mbtool") && !namespace.equals("minecraft") && ModList.get().isLoaded(namespace)) return namespace;
        Map<String,Integer> counts = new TreeMap<>();
        shape.getBlocks().values().forEach(state -> {
            String mod = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
            if (!mod.equals("minecraft")) counts.merge(mod, 1, Integer::sum);
        });
        return counts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("minecraft");
    }
    public static boolean available(String id) {
        return !Set.of("immersivepetroleum", "immersivetechnology", "immersivegeology").contains(id) || ModList.get().isLoaded(id);
    }
    public static boolean matches(String selection, String id) {
        return selection.equals(ALL) || selection.equals(id) || selection.equals(FAMILY) && MEK.contains(id);
    }
    public static Component label(String id) {
        if (id.equals(ALL)) return Component.translatable("reforged_builder.all");
        if (id.equals(FAMILY)) return Component.translatable("reforged_builder.mek_family");
        return Component.literal(ModList.get().getModContainerById(id).map(m -> m.getModInfo().getDisplayName()).orElse(id));
    }
}

