package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.MissileSpecs;
import ua.zentix.incoming.command.IncomingCommand;
import ua.zentix.incoming.strike.WeaponType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=IncomingCommand.class,remap=false)
public abstract class IncomingCommandMixin {
    @Inject(method="names",at=@At("HEAD"),cancellable=true)
    private static void names(WeaponType w,CallbackInfoReturnable<String[]> cir){if(MissileSpecs.ours(w))cir.setReturnValue(new String[]{w.getSerializedName()});}
}
