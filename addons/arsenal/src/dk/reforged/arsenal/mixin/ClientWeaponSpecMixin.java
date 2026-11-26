package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.MissileSpecs;
import dk.reforged.arsenal.client.ArsenalClient;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.strike.WeaponType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=ClientWeaponSpec.class,remap=false)
public abstract class ClientWeaponSpecMixin {
    @Inject(method="of",at=@At("HEAD"),cancellable=true)
    private static void spec(WeaponType w,CallbackInfoReturnable<ClientWeaponSpec> cir){if(MissileSpecs.ours(w))cir.setReturnValue(ArsenalClient.spec(w));}
}
