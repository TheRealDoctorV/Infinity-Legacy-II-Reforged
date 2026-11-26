package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.MissileSpecs;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.strike.WeaponType;

/** Incoming 3.13.0 queues this extra rubble pass after the actual blast.
 * Keep that late second wave out of our conventional strikes. The native
 * blast, fragments, crater, flash, smoke and original weapons are untouched. */
@Mixin(targets="ua.zentix.incoming.warhead.Warheads$SurfaceBlast", remap=false)
public abstract class ConventionalDebrisMixin {
    @Shadow @Final private WeaponType weapon;

    @Inject(method="lambda$tick$2(ZLnet/minecraft/server/level/ServerLevel;)I",
            at=@At("HEAD"), cancellable=true, require=1)
    private void reforged$skipLateRubble(boolean missile, ServerLevel level,
                                         CallbackInfoReturnable<Integer> cir) {
        if (MissileSpecs.ours(weapon)) cir.setReturnValue(0);
    }
}
