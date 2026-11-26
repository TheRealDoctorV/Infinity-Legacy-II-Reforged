package dk.reforged.additions;
import com.tacz.guns.api.entity.ReloadState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=com.tacz.guns.entity.shooter.LivingEntitySprint.class, remap=false)
abstract class ServerSprintMixin {
    // Only remove the reload veto from sprint arbitration. Reload timing is owned by TaCZ.
    @Redirect(method="getProcessedSprintStatus", at=@At(value="INVOKE",target="Lcom/tacz/guns/api/entity/ReloadState$StateType;isReloading()Z"))
    private boolean permitSprintDuringReload(ReloadState.StateType state) { return false; }
}
