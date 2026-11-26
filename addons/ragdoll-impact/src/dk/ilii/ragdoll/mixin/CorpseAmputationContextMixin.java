package dk.ilii.ragdoll.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dk.ilii.ragdoll.CaliberAmputation;
import com.raiiiden.ragdollified.api.RagdollImpulse;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(targets="com.raiiiden.ragdollifiedamp.CorpseAmputationListener",remap=false)
public abstract class CorpseAmputationContextMixin {
 @WrapMethod(method="onRagdollImpulse(Lnet/minecraft/server/level/ServerPlayer;Lcom/raiiiden/ragdollified/api/RagdollImpulse;)V")
 private void ilii$corpse(ServerPlayer sender,RagdollImpulse impulse,Operation<Void> original){
  Double previous=CaliberAmputation.enter(CaliberAmputation.fromCorpseImpulse(impulse));
  try{original.call(sender,impulse);}finally{CaliberAmputation.restore(previous);}
 }
}
