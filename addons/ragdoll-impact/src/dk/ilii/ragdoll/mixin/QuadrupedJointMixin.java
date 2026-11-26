package dk.ilii.ragdoll.mixin;
import javax.vecmath.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(targets="com.raiiiden.ragdollified.RagdollBodyFactory",remap=false)
public abstract class QuadrupedJointMixin {
 @ModifyArgs(method={"buildEquineJoints","buildQuadJoints","buildRavagerJoints"},at=@At(value="INVOKE",target="Lcom/raiiiden/ragdollified/RagdollBodyFactory;joint(Lcom/raiiiden/ragdollified/physics/PhysicsWorld;Lcom/raiiiden/ragdollified/physics/PhysicsBody;Lcom/raiiiden/ragdollified/physics/PhysicsBody;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;)Lcom/raiiiden/ragdollified/physics/PhysicsConstraint;"),require=12)
 private static void ilii$loosenLegs(Args args){
  Vector3f lower=args.get(6),upper=args.get(7);
  // Only the narrow leg joints; leave the neck and all other rigs intact.
  if(Math.abs(lower.y)>12.01f||Math.abs(upper.y)>12.01f||Math.abs(lower.z)>15.01f||Math.abs(upper.z)>15.01f)return;
  args.set(6,new Vector3f(-85f,-30f,-55f));
  args.set(7,new Vector3f(85f,30f,55f));
  if(Boolean.getBoolean("ilii.ragdoll.qa"))System.out.println("[ILII RAGDOLL QA] Relaxed quadruped hip");
 }
}
