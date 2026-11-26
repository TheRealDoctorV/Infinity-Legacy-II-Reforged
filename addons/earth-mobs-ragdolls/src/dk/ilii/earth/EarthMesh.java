package dk.ilii.earth;

import com.mojang.blaze3d.vertex.*;
import com.raiiiden.ragdollified.RagdollTransform;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import org.joml.*;
import java.util.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.lang.Math;

/** Reuse the visible mob mesh and all its material layers; skin each original cube as one rigid shape. */
public final class EarthMesh {
    public interface Owner { Skin earth$skin(); }

    private record Vertex(Vector3f pos, Vector3f normal, int color, float u, float v, int light) {}
    private record Batch(RenderType material, int joint, List<Vertex> vertices) {}
    private record Frame(Vector3f pos, Quaternionf rotation) {}
    private record Snapshot(String type, int tick, float yaw, List<Batch> geometry) {}
    private static final Map<ClientLevel, Map<Integer,Snapshot>> snapshots = new WeakHashMap<>();
    private static synchronized Snapshot lookup(ClientLevel level,int id) {
        var map=snapshots.get(level);
        return map==null ? null : map.get(id);
    }
    private static synchronized void store(LivingEntity entity,Snapshot snap) {
        if (!(entity.level() instanceof ClientLevel level)) return;
        var map=snapshots.computeIfAbsent(level,ignored->new LinkedHashMap<>());
        map.remove(entity.getId());
        map.put(entity.getId(),snap);
        if(map.size()>192) map.remove(map.keySet().iterator().next());
    }
    private static Recorder active;
    private static final long MAX_VERTICES = 40000;

    public static Recorder start(LivingEntity mob, PoseStack pose) {
        if (active!=null || !mob.isAlive() || !"earthmobsmod".equals(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace())) return null;
        Snapshot last=lookup((ClientLevel)mob.level(),mob.getId());
        if(last!=null && mob.tickCount-last.tick() < 30) return null;
        return active=new Recorder(mob,pose);
    }

    public static void beginCube() { if(active!=null) active.group=++active.sequence; }
    public static void endCube() { if(active!=null) active.group=0; }

    public static final class Recorder {
        final LivingEntity mob;
        final Matrix4f inverse;
        final Matrix3f normalInverse;
        final Map<RenderType,Buffer> buffers=new LinkedHashMap<>();
        final Map<Integer,Map<RenderType,List<Vertex>>> cubes=new LinkedHashMap<>();
        int group, sequence, count;
        Recorder(LivingEntity mob,PoseStack pose) {
            this.mob=mob;
            inverse=new Matrix4f(pose.last().pose()).invert();
            normalInverse=new Matrix3f(pose.last().normal()).invert();
        }
        public MultiBufferSource mirror(MultiBufferSource original) {
            return type -> {
                VertexConsumer live=original.getBuffer(type);
                if(type.isOutline() || type.mode()!=VertexFormat.Mode.QUADS) return live;
                return VertexMultiConsumer.create(live,buffers.computeIfAbsent(type,k->new Buffer(this,k)));
            };
        }
        public void finish(boolean completed) {
            active=null;
            if(!completed || count>=MAX_VERTICES) return;
            buffers.values().forEach(Buffer::flush);
            List<Batch> geometry=new ArrayList<>();
            for(var cube:cubes.entrySet()) {
                for(var material:cube.getValue().entrySet()) {
                    var vertices=material.getValue();
                    if(vertices.size()%4==0) geometry.add(new Batch(material.getKey(),cube.getKey(),vertices));
                }
            }
            if(!geometry.isEmpty()) store(mob,new Snapshot(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString(),mob.tickCount,mob.yBodyRot,geometry));
        }
    }

    private static final class Buffer implements VertexConsumer {
        final Recorder recorder;
        final RenderType material;
        boolean pending;
        int group, color, light, quadIndex, looseGroup;
        float x,y,z,u,v,nx,ny,nz;
        Buffer(Recorder recorder,RenderType material) { this.recorder=recorder;this.material=material; }
        public VertexConsumer addVertex(float x,float y,float z) {
            flush();pending=true;this.x=x;this.y=y;this.z=z;color=-1;light=0;nx=0;ny=1;nz=0;u=v=0;
            if(recorder.group==0 && quadIndex++%4==0) looseGroup=++recorder.sequence;
            group=recorder.group==0?looseGroup:recorder.group;
            return this;
        }
        public VertexConsumer setColor(int r,int g,int b,int a) { color=a<<24|r<<16|g<<8|b;return this; }
        public VertexConsumer setUv(float u,float v){this.u=u;this.v=v;return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){light=u|(v<<16);return this;}
        public VertexConsumer setNormal(float x,float y,float z){nx=x;ny=y;nz=z;return this;}
        void flush() {
            if(!pending) return;
            pending=false;
            if(++recorder.count>=MAX_VERTICES) return;
            Vector3f pos=recorder.inverse.transformPosition(new Vector3f(x,y,z));
            Vector3f norm=recorder.normalInverse.transform(new Vector3f(nx,ny,nz));
            if(!pos.isFinite()||!norm.isFinite()) return;
            recorder.cubes.computeIfAbsent(group,k->new LinkedHashMap<>()).computeIfAbsent(material,k->new ArrayList<>()).add(new Vertex(pos,norm,color,u,v,light));
        }
    }

    public static Skin bind(ClientRagdoll rag,ClientRagdoll.SpawnData data) {
        if(data.mobType==null || !data.mobType.startsWith("earthmobsmod:") || rag.ragdollParts.isEmpty()) return null;
        var level=Minecraft.getInstance().level;
        if(level==null) return null;
        Snapshot snap=lookup(level,data.originalEntityId);
        if(snap==null || !snap.type().equals(data.mobType)) return null;
        List<Frame> joints=new ArrayList<>();
        for(var body:rag.ragdollParts) {
            var center=new javax.vecmath.Vector3f();var rotation=new javax.vecmath.Quat4f();
            body.getPosition(center);body.getRotation(rotation);
            joints.add(new Frame(new Vector3f((float)(center.x-data.position.x),(float)(center.y-data.position.y),(float)(center.z-data.position.z)),
                new Quaternionf(rotation.x,rotation.y,rotation.z,rotation.w).conjugate()));
        }
        Quaternionf delta=new Quaternionf().rotateY((float)Math.toRadians(snap.yaw()-data.yRot));
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY), max = new Vector3f(Float.NEGATIVE_INFINITY);
        for (Batch cube : snap.geometry()) for (Vertex v : cube.vertices()) {min.min(v.pos());max.max(v.pos());}
        if(!min.isFinite() || !max.isFinite() || max.distance(min)>20) return null;
        Vector3f meshCentre=new Vector3f(min).add(max).mul(.5f).rotate(delta);
        Vector3f toTorso=new Vector3f(joints.get(0).pos()).sub(meshCentre);
        var slots=new LinkedHashMap<RenderType,Map<Integer,List<Vertex>>>();
        for(Batch cube:snap.geometry()) {
            Vector3f centre=new Vector3f();
            for(Vertex v:cube.vertices()) centre.add(v.pos());
            centre.div(cube.vertices().size()).rotate(delta).add(toTorso);
            int index=0;
            for(int j=1;j<joints.size();j++) if(centre.distanceSquared(joints.get(j).pos())<centre.distanceSquared(joints.get(index).pos())) index=j;
            List<Vertex> bound=slots.computeIfAbsent(cube.material(),k->new LinkedHashMap<>()).computeIfAbsent(index,k->new ArrayList<>());
            for(Vertex v:cube.vertices()) {
                var pos=new Vector3f(v.pos()).rotate(delta).add(toTorso).sub(joints.get(0).pos());
                var normal=new Vector3f(v.normal()).rotate(delta);
                bound.add(new Vertex(pos,normal,v.color(),v.u(),v.v(),v.light()));
            }
        }
        List<Batch> result=new ArrayList<>();
        slots.forEach((material,byJoint)->byJoint.forEach((joint,vs)->result.add(new Batch(material,joint,vs))));
        return new Skin(result,joints,data.yRot,data.originalEntityId,rag.getModelType().name());
    }

    public static final class Skin {
        private final List<Batch> geometry;
        private final List<Frame> bind;
        private final float yaw;
        private final boolean sideRest;
        private final float sideAngle;
        private final float mobilityAtRest;
        private boolean contactLogged;
        private final float[] heights;
        private int restSide;
        private boolean choseSide;
        private final List<Vector3f>[] hull;
        @SuppressWarnings("unchecked")
        private Skin(List<Batch> geometry,List<Frame> bind,float yaw,int id,String rig) {
            this.yaw=(float)Math.toRadians(-yaw);
            restSide=(id&1)==0?1:-1;
            sideAngle=switch(rig){case "SPIDER"->2.70f;case "LLAMA"->1.48f;default->1.38f;};
            mobilityAtRest=rig.equals("SNOW_GOLEM")?.055f:.20f;
            sideRest=switch(rig){case "QUADRUPED","WOLF","LLAMA","SPIDER","CHICKEN","RABBIT","SNOW_GOLEM"->true;default->false;};
            this.geometry=geometry;this.bind=bind;
            hull=(List<Vector3f>[])new List<?>[bind.size()];
            for(int k=0;k<hull.length;k++) hull[k]=new ArrayList<>();
            for(Batch batch:geometry){
                if(batch.material()!=geometry.getFirst().material()) continue;
                var bounds=hull[batch.joint()];
                // Unique vertices from the original mesh give a tighter floor contact than an axis-aligned box.
                var seen=new HashSet<Vector3f>(bounds);
                for(Vertex v:batch.vertices()) if(seen.add(v.pos())) bounds.add(v.pos());
            }
            heights=new float[Arrays.stream(hull).mapToInt(List::size).sum()];
        }
        public boolean render(ClientRagdoll rag, PoseStack pose,MultiBufferSource buffers,int light) {
            var torso=rag.getSmoothedTransform(0);
            if(torso==null) return false;
            var rootWorld=new Vector3f(torso.position.x,torso.position.y,torso.position.z);
            var restRoot=bind.get(0);
            var rootRot=new Quaternionf(torso.rotation.x,torso.rotation.y,torso.rotation.z,torso.rotation.w).mul(restRoot.rotation());
            var game=Minecraft.getInstance();
            float groundY=Float.NaN;
            if(game.level!=null && game.player!=null && !rag.isSettledOnLiquid()) {
                Vec3 start=new Vec3(rootWorld.x,rootWorld.y+.35,rootWorld.z);
                var hit=game.level.clip(new ClipContext(start,start.add(0,-2.5,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,game.player));
                if(hit.getType()==HitResult.Type.BLOCK) groundY=(float)hit.getLocation().y;
            }
            float nearFloor=Float.isFinite(groundY)? Math.clamp((1.0f-(rootWorld.y-groundY))/.48f,0,1) : 0;
            if(rag.isSettled() && Float.isFinite(groundY)) nearFloor=1;
            float resting=Math.clamp((rag.getTicksExisted()-5)/14f,0,1)*nearFloor;
            if(sideRest && resting>0) {
                var forward=new Vector3f((float)Math.sin(yaw),0,(float)Math.cos(yaw)).rotate(rootRot);
                float heading=forward.x*forward.x+forward.z*forward.z<.02f?yaw:(float)Math.atan2(forward.x,forward.z);
                var up=new Vector3f(0,1,0).rotate(rootRot);
                float lean=up.x*(float)Math.cos(heading)-up.z*(float)Math.sin(heading);
                if(!choseSide && Math.abs(lean)>.12f){restSide=lean>0?-1:1;choseSide=true;}
                var side=new Quaternionf().rotateY(heading).rotateZ(restSide*sideAngle).rotateY(-yaw);
                rootRot.slerp(side,resting);
            }
            Frame[] frames=new Frame[bind.size()];
            float bottom=Float.POSITIVE_INFINITY;
            int count=0;
            for(int k=0;k<bind.size();k++) {
                var current=rag.getSmoothedTransform(k);
                if(current==null) continue;
                var rest=bind.get(k);
                var relative=new Vector3f(rest.pos()).sub(restRoot.pos());
                var jointRot=new Quaternionf(current.rotation.x,current.rotation.y,current.rotation.z,current.rotation.w).mul(rest.rotation());
                // A vanilla collision limb may be much smaller than the corresponding Earth Mobs part.
                // Limit its displacement from the captured pose while leaving the torso free to tumble.
                float mobility=sideRest ? .32f+(mobilityAtRest-.32f)*resting : .5f;
                if(k==0) mobility=0;
                var rot=new Quaternionf(rootRot).slerp(jointRot,mobility);
                var posedCentre=new Vector3f(relative).rotate(rootRot).add(rootWorld).lerp(new Vector3f(current.position.x,current.position.y,current.position.z),mobility);
                var origin=posedCentre.sub(new Vector3f(relative).rotate(rot));
                frames[k]=new Frame(origin,rot);
                for (var v:hull[k]) {
                    float y=origin.y + (2*(rot.x*rot.y+rot.w*rot.z))*v.x + (1-2*(rot.x*rot.x+rot.z*rot.z))*v.y + (2*(rot.y*rot.z-rot.w*rot.x))*v.z;
                    bottom=Math.min(y,bottom);
                    heights[count++]=y;
                }
            }
            float adjust=0;
            if(Float.isFinite(groundY)&&Float.isFinite(bottom)) {
                float support=bottom;
                if(count>10 && resting>.01f){
                    // An isolated ear or paw should not hold up the whole body.
                    Arrays.sort(heights,0,count);
                    support+=Math.min(.24f,heights[(int)(count*.10f)]-bottom)*resting;
                }
                float penetration=groundY+.003f-support;
                adjust=penetration>=0 ? penetration : penetration*resting;
            }
            if(!contactLogged && rag.getTicksExisted()>55 && Float.isFinite(groundY) && Boolean.getBoolean("ilii.ragdoll.qa")){
                contactLogged=true;
                com.mojang.logging.LogUtils.getLogger().info("Earth mesh floor {} gap={} root={} bottom={} adjust={} floor={} vertices={} materials={}",rag.getMobType(),bottom+adjust-groundY,rootWorld,bottom,adjust,groundY,count,geometry.stream().map(Batch::material).distinct().count());
            }
            for(Batch b:geometry) {
                Frame frame=frames[b.joint()];if(frame==null) continue;
                pose.pushPose();
                try {
                    pose.translate(frame.pos().x,frame.pos().y+adjust,frame.pos().z);
                    pose.mulPose(frame.rotation());
                    var target=buffers.getBuffer(b.material());
                    for(Vertex v:b.vertices()) {
                        int packed=v.light()==0xF000F0?0xF000F0:light;
                        target.addVertex(pose.last(),v.pos().x,v.pos().y,v.pos().z).setColor(v.color()).setUv(v.u(),v.v())
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(pose.last(),v.normal().x,v.normal().y,v.normal().z);
                    }
                } finally {pose.popPose();}
            }
            return true;
        }
    }
}

