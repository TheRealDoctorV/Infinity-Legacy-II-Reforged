package dk.ilii.mining.mixin;

import java.util.Arrays;
import com.crist.celestech.espacio.Mineria;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Mineria.Mineral.class, remap = false)
public abstract class MineralExpansionMixin {
    @Shadow @Final @Mutable private static Mineria.Mineral[] $VALUES;

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
    private static void ilii$appendMinerals(CallbackInfo callback) {
        // Append only: the original 12 ordinals, including saved prospecting targets,
        // remain unchanged. Both client and server receive the exact same expansion.
        int n = $VALUES.length;
        Mineria.Mineral[] values = Arrays.copyOf($VALUES, n + 3);
        values[n] = MineralConstructor.ilii$create("ILII_ALLTHEMODIUM", n, "allthemodium:raw_allthemodium", 0xFFF2BE42, 40.0);
        values[n+1] = MineralConstructor.ilii$create("ILII_VIBRANIUM", n+1, "allthemodium:raw_vibranium", 0xFF55DD99, 80.0);
        values[n+2] = MineralConstructor.ilii$create("ILII_UNOBTAINIUM", n+2, "allthemodium:raw_unobtainium", 0xFFBB77EE, 160.0);
        $VALUES = values;
    }
}
