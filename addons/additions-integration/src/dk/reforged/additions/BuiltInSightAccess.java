package dk.reforged.additions;
import com.raiiiden.taczadditions.client.VariableZoomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value=VariableZoomState.class, remap=false)
interface BuiltInSightAccess {
    @Accessor("builtIn") static boolean isBuiltIn() { throw new AssertionError(); }
    @Accessor("builtInZoomNumber") static void setSightIndex(int index) { throw new AssertionError(); }
    @Accessor("builtInZoomNumber") static int sightIndex() { throw new AssertionError(); }
}
