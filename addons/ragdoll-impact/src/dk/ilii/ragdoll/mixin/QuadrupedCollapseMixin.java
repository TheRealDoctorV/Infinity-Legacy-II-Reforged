package dk.ilii.ragdoll.mixin;
import com.raiiiden.ragdollified.MobModelHelper;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.client.ClientPhysicsWorld;
import com.raiiiden.ragdollified.physics.PhysicsBody;
import com.raiiiden.ragdollified.physics.PhysicsConstraint;
import com.raiiiden.ragdollified.RagdollBodyFactory;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import javax.vecmath.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ClientRagdoll.class,remap=false)
public abstract class QuadrupedCollapseMixin {
 private static boolean ilii$needsCollapse(MobModelHelper.ModelType type){
  return type==MobModelHelper.ModelType.EQUINE||type==MobModelHelper.ModelType.QUADRUPED||type==MobModelHelper.ModelType.GOAT||type==MobModelHelper.ModelType.RAVAGER;
 }
 @Shadow @Final public List<PhysicsBody> ragdollParts;
 @Shadow @Final private List<PhysicsConstraint> ragdollJoints;
 @Shadow @Final private MobModelHelper.ModelType modelType;
 @WrapOperation(method={"updateAirborneRelaxation","releaseFlail"},at=@At(value="INVOKE",target="Lcom/raiiiden/ragdollified/RagdollBodyFactory;applyRelaxation(Ljava/util/List;IF)V"))
 private void ilii$keepLimbsLimp(List<PhysicsConstraint> joints,int first,float scale,Operation<Void> original){
  if(ilii$needsCollapse(modelType)){
   for(PhysicsConstraint joint:joints)joint.relaxToRest(0,0,0);
  }else original.call(joints,first,scale);
 }
 @Inject(method="<init>",at=@At("RETURN"))
 private void ilii$loseBalance(ClientRagdoll.SpawnData data,ClientPhysicsWorld world,CallbackInfo ci){
  if(world==null||data.isSwimming||ragdollParts.isEmpty())return;
  if(!ilii$needsCollapse(data.modelType))return;
  // Rest-pose motors otherwise pull the dead animal back toward standing.
  for(PhysicsConstraint joint:ragdollJoints)joint.relaxToRest(0,0,0);
  PhysicsBody torso=ragdollParts.get(0);Quat4f q=new Quat4f();torso.getRotation(q);
  Matrix3f rotation=new Matrix3f();rotation.set(q);
  Vector3f up=new Vector3f(0,1,0);rotation.transform(up);
  if(up.y<.7f)return;
  // A standing four-legged rig otherwise balances indefinitely on its stiff legs.
  // Give the newly dead body one bounded loss-of-balance rotation; gravity and
  // the native solver handle the fall from here. Never modify live entities.
  Vector3f axis=new Vector3f(0,0,1);rotation.transform(axis);
  float side=(data.originalEntityId&1)==0?1f:-1f;
  if(data.hitImpulse!=null){Vector3f right=new Vector3f(1,0,0);rotation.transform(right);
   double lateral=right.x*data.hitImpulse.x+right.z*data.hitImpulse.z;
   if(Math.abs(lateral)>.1)side=lateral>0?-1f:1f;
  }
  Vector3f existingSpin=new Vector3f();torso.getAngularVelocity(existingSpin);
  float roll=existingSpin.dot(axis);
  // Follow the impact's existing roll rather than accidentally cancelling it.
  if(Math.abs(roll)>.1f)side=roll>0?1f:-1f;
  // Low, wide quadrupeds need more roll to clear their four-point support.
  axis.scale((data.modelType==MobModelHelper.ModelType.EQUINE?5f:7f)*side);
  Vector3f center=new Vector3f();float total=0;
  for(PhysicsBody b:ragdollParts){if(b.isStatic()||b.getInvMass()<=0)continue;float mass=1f/b.getInvMass();Vector3f p=new Vector3f();b.getCenterOfMassPosition(p);p.scale(mass);center.add(p);total+=mass;}
  if(total<=0)return;center.scale(1f/total);
  for(PhysicsBody b:ragdollParts){if(b.isStatic())continue;
   Vector3f p=new Vector3f(),v=new Vector3f(),kick=new Vector3f(),omega=new Vector3f();
   b.getCenterOfMassPosition(p);p.sub(center);kick.cross(axis,p);
   b.getLinearVelocity(v);v.add(kick);b.setLinearVelocity(v);
   b.getAngularVelocity(omega);omega.add(axis);b.setAngularVelocity(omega);b.activate();
  }
  if(Boolean.getBoolean("ilii.ragdoll.qa"))System.out.println("[ILII RAGDOLL QA] Quadruped loss of balance "+data.mobType);
 }
}
