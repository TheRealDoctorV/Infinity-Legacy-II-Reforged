package dk.reforged.powahars;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;

/** Drop a removed key before vanilla resolves registry references in older saves. */
public final class LegacyComponents {
    private LegacyComponents() {}

    public static <A> Codec<A> without(Codec<A> vanilla, String removedKey, boolean enchantmentLevels) {
        return Codec.of(vanilla, new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                // ItemEnchantments accepts both {levels:{...},show_in_tooltip:...} and a bare level map.
                T levels = enchantmentLevels ? ops.get(input, "levels").result().orElse(null) : null;
                T map = levels == null ? input : levels;
                if (ops.get(map, removedKey).result().isPresent()) {
                    T cleaned = ops.remove(map, removedKey);
                    input = levels == null ? cleaned : ops.set(input, "levels", cleaned);
                }
                return vanilla.decode(ops, input);
            }
        });
    }
}
