package dk.ilii.ragdoll.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dk.ilii.ragdoll.CaliberAmputation;
import dk.ilii.ragdoll.CompatibilityPolicy;
import com.raiiiden.ragdollified.config.RagdollifiedConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="com.raiiiden.ragdollifiedamp.AmputationHandler",remap=false)
public abstract class AmputationContextMixin {
 @WrapMethod(method="onLivingDamage")
 private static void ilii$living(LivingEntity victim,DamageSource source,float blow,float damage,Operation<Void> original){
  Double previous=CaliberAmputation.enter(CaliberAmputation.fromSource(source));
  try{original.call(victim,source,blow,damage);}finally{CaliberAmputation.restore(previous);}
 }
 @WrapMethod(method="onLivingDeath")
 private static void ilii$death(LivingEntity victim,DamageSource source,Operation<Void> original){
  Double previous=CaliberAmputation.enter(CaliberAmputation.fromSource(source));
  try{original.call(victim,source);}finally{CaliberAmputation.restore(previous);}
 }
 @Inject(method="isEligible",at=@At("RETURN"),cancellable=true)
 private static void ilii$protectModels(LivingEntity victim,CallbackInfoReturnable<Boolean> cir){
  if(!cir.getReturnValueZ() || victim==null || victim instanceof Player) return;
  String id=EntityType.getKey(victim.getType()).toString();
  // Piglich has a custom whole-corpse mesh, but no matching detached-limb renderer yet.
  if(CompatibilityPolicy.NATIVE_DEATH.contains(id) || id.equals("allthemodium:piglich") ||
    !RagdollifiedConfig.isRagdollEnabledFor(id,false,victim.level().dimension().location().toString())) cir.setReturnValue(false);
 }
}
