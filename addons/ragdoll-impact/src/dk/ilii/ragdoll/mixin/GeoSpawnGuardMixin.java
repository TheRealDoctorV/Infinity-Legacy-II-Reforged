package dk.ilii.ragdoll.mixin;
import dk.ilii.ragdoll.GeoCorpseMesh;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.raiiiden.ragdollified.client.ClientRagdollManager",remap=false)
public abstract class GeoSpawnGuardMixin {
    @Inject(method="isSupportedSpawn(Lcom/raiiiden/ragdollified/client/ClientRagdoll$SpawnData;Z)Z",at=@At("HEAD"),cancellable=true)
    private static void ilii$neverGuessSpecialModels(ClientRagdoll.SpawnData data,boolean force,CallbackInfoReturnable<Boolean> cir) {
        if(!GeoCorpseMesh.supports(data.mobType) || GeoCorpseMesh.prepared(data.originalEntityId))return;
        var mc=Minecraft.getInstance();
        if(mc.isSameThread() && mc.level!=null && mc.level.getEntity(data.originalEntityId) instanceof LivingEntity entity)GeoCorpseMesh.prepare(entity);
        // A corpse received after reconnect may no longer have a source entity.
        // In that case omit it instead of displaying a wrongly skinned vanilla mob.
        if(!GeoCorpseMesh.prepared(data.originalEntityId))cir.setReturnValue(false);
    }
}
