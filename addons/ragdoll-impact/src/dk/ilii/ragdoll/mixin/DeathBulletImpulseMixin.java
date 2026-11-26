package dk.ilii.ragdoll.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.raiiiden.ragdollified.config.RagdollifiedConfig;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import dk.ilii.ragdoll.CaliberImpulse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(targets="com.raiiiden.ragdollified.ServerRagdollHitTracker",remap=false)
public abstract class DeathBulletImpulseMixin {
 @ModifyExpressionValue(method="onTaczHurtPre",at=@At(value="INVOKE",target="Lcom/raiiiden/ragdollified/ServerRagdollHitTracker;getFloat(Ljava/lang/Object;Ljava/lang/String;)F"),require=1)
 private static float ilii$weaponImpulseWeight(float damage,Object event){
  if(!(event instanceof EntityHurtByGunEvent hit)||!Float.isFinite(damage)||damage<=0||!RagdollifiedConfig.get(RagdollifiedConfig.HIT_IMPULSE_DAMAGE_SCALING))return damage;
  var ammo=CaliberImpulse.ammo(hit.getBullet() instanceof EntityKineticBullet b?b:null,hit.getGunId());
  double factor=CaliberImpulse.factor(ammo);
  // Encode the caliber into the native sqrt(weight/reference) impulse channel.
  // The real damage event stays completely untouched.
  float weight=(float)(RagdollifiedConfig.get(RagdollifiedConfig.HIT_IMPULSE_DAMAGE_REFERENCE)*factor*factor);
  if(Boolean.getBoolean("ilii.ragdoll.qa"))System.out.println("[ILII RAGDOLL QA] Death bullet "+hit.getGunId()+" ammo="+ammo+" damage="+damage+" factor="+factor+" impulseWeight="+weight);
  // This is only the ragdoll's stored impulse weight, not the damage event.
  return weight;
 }
}
