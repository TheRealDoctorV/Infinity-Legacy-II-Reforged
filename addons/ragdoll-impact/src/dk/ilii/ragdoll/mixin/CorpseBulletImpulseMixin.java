package dk.ilii.ragdoll.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.raiiiden.ragdollified.config.RagdollifiedConfig;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.api.TimelessAPI;
import dk.ilii.ragdoll.CaliberImpulse;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(targets="com.raiiiden.ragdollified.client.RagdollProjectileImpulseHandler",remap=false)
public abstract class CorpseBulletImpulseMixin {
 @ModifyExpressionValue(method="sweep(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V",at=@At(value="INVOKE",target="Ljava/lang/Math;min(DD)D"),require=1)
 private static double ilii$weaponStrength(double original,Projectile projectile,Vec3 start,Vec3 end,Vec3 travel){
  if(!(projectile instanceof EntityKineticBullet bullet))return original;
  var ammo=CaliberImpulse.ammo(bullet,bullet.getGunId());
  double base=RagdollifiedConfig.get(RagdollifiedConfig.HIT_IMPULSE_BODY);
  double factor=RagdollifiedConfig.get(RagdollifiedConfig.HIT_IMPULSE_DAMAGE_SCALING)?CaliberImpulse.factor(ammo):1;
  // Native packets reject vectors longer than 50. Reserve room for the
  // subsequent 1.25 head multiplier and 0.08 lift, even for an upward shot:
  // 36.5 * 1.25 * 1.08 = 49.275. Do not weaken server validation.
  double result=Math.min(36.5,base*factor);
  if(Boolean.getBoolean("ilii.ragdoll.qa"))System.out.println("[ILII RAGDOLL QA] Corpse bullet "+bullet.getGunId()+" ammo="+ammo+" factor="+factor+" original="+original+" strength="+result);
  return result;
 }
}
