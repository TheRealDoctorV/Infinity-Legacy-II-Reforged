package dk.reforged.arsenal.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ua.zentix.incoming.nuclear.model.CraterModel;

/**
 * Gameplay excavation curve for the addon's sub-kiloton warheads.
 * Native radius/depth use kt^0.3. Below 1 kt, use kt^0.1 instead, keeping
 * soil and world-scale factors, and joining the unchanged 1 kt profile.
 * This is keyed to physical yield (also on a carrier), not a render entity.
 * It does not change charge craters, blast/heat/radiation, or eligibility:
 * Incoming still owns the surface-burst checks, queue, terrain and persistence.
 */
@Mixin(value=CraterModel.class,remap=false)
public abstract class TacticalCraterMixin {
    @ModifyReturnValue(method={"radius","depth"},at=@At("RETURN"))
    private static double tacticalProfile(double original,double yieldKt,CraterModel.Soil soil){
        return yieldKt>=0.01&&yieldKt<1.0 ? original*Math.pow(yieldKt,-0.2) : original;
    }
}
