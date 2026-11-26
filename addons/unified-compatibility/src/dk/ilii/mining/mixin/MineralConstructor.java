package dk.ilii.mining.mixin;

import com.crist.celestech.espacio.Mineria;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = Mineria.Mineral.class, remap = false)
public interface MineralConstructor {
    @Invoker("<init>")
    static Mineria.Mineral ilii$create(String name, int ordinal, String item, int color, double value) {
        throw new AssertionError("Mixin constructor not applied");
    }
}
