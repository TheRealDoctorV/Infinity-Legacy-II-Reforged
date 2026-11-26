package dk.reforged.powahars.mixin;

import com.mojang.serialization.Codec;
import dk.reforged.powahars.LegacyComponents;
import net.minecraft.core.component.DataComponentPatch;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DataComponentPatch.class, remap = false)
abstract class ComponentPatchMixin {
    @Shadow @Final @Mutable public static Codec<DataComponentPatch> CODEC;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void migrateLegacyData(CallbackInfo callback) {
        CODEC = LegacyComponents.without(CODEC, "ars_nouveau:reactive_caster", false);
    }
}
