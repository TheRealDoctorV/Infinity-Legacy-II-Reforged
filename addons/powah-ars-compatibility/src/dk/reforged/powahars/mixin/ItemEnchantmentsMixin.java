package dk.reforged.powahars.mixin;

import com.mojang.serialization.Codec;
import dk.reforged.powahars.LegacyComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemEnchantments.class, remap = false)
abstract class ItemEnchantmentsMixin {
    @Shadow @Final @Mutable public static Codec<ItemEnchantments> CODEC;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void migrateLegacyData(CallbackInfo callback) {
        CODEC = LegacyComponents.without(CODEC, "ars_nouveau:reactive", true);
    }
}
