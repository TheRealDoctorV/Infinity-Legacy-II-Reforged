package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.TacticalIcbmEntity;
import dk.reforged.arsenal.client.TacticalModels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.entity.StrikeProjectile;

@Mixin(targets="ua.zentix.incoming.client.fx.Exhaust",remap=false)
public abstract class TacticalExhaustMixin {
    @Inject(method="nozzles",at=@At("HEAD"),cancellable=true)
    private static void arsenal$nozzle(StrikeProjectile entity,CallbackInfoReturnable<ClientWeaponSpec.ClientAirframe> cir) {
        if(entity instanceof TacticalIcbmEntity)cir.setReturnValue(TacticalModels.spec().airframe());
    }
}
