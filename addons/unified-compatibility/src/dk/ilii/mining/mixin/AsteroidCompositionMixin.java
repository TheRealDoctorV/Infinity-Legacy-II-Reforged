package dk.ilii.mining.mixin;

import com.crist.celestech.espacio.Mineria;
import com.crist.celestech.espacio.TipoCuerpo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(targets = "com.crist.celestech.espacio.Composicion", remap = false)
public abstract class AsteroidCompositionMixin {
    @ModifyArgs(method = "de", at = @At(value = "INVOKE", target = "Lcom/crist/celestech/espacio/Composicion;<init>(Lcom/crist/celestech/espacio/Composicion$Subtipo;D[ILcom/crist/celestech/espacio/Mineria$Mineral;)V"), require = 1)
    private static void ilii$commonVein(Args args, long seed, TipoCuerpo type) {
        // Keep the native six base minerals, native rare veins, and seven-vein UI.
        // Every remaining metal/core body gets one plentiful ATM deposit.
        if (args.get(3) != null) return;
        String name = null;
        if (type == TipoCuerpo.ASTEROIDE_METALICO) name = "ILII_ALLTHEMODIUM";
        if (type == TipoCuerpo.ASTEROIDE_NUCLEO)
            name = (mix(seed) & 1) == 0 ? "ILII_VIBRANIUM" : "ILII_UNOBTAINIUM";
        if (name != null) {
            Mineria.Mineral common = Mineria.Mineral.valueOf(name);
            int[] weights = args.get(2);
            weights[common.ordinal()] = 30;
            // Do not label these common deposits as a native "rare vein".
        }
    }

    @Unique
    private static long mix(long seed) {
        long x = seed ^ 0x494C49494D494E45L;
        x = (x ^ (x >>> 30)) * 0xbf58476d1ce4e5b9L;
        x = (x ^ (x >>> 27)) * 0x94d049bb133111ebL;
        return x ^ (x >>> 31);
    }
}
