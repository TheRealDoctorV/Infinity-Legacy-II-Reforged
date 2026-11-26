package dk.ilii.ragdoll;

import com.mojang.blaze3d.vertex.*;
import com.raiiiden.ragdollified.RagdollTransform;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.physics.PhysicsBody;
import dk.ilii.ragdoll.mixin.GeoScaleAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.*;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.*;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.util.RenderUtil;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;

/** Copies installed mod geometry/UVs once, then binds its named bones to physics parts.
 * No source-model mutation, per-frame baking, texture duplication or entity retention. */
public final class GeoCorpseMesh {
    private record Vertex(Vector3f position, Vector3f normal, float u, float v, int part) {}
    private final ResourceLocation texture;
    private final List<Vertex> vertices;
    private static final Map<Integer,GeoCorpseMesh> CAPTURED=new ConcurrentHashMap<>();
    private GeoCorpseMesh(ResourceLocation texture, List<Vertex> vertices) { this.texture=texture;this.vertices=List.copyOf(vertices); }
    public static boolean supports(String id) { return id.startsWith("creeperoverhaul:") || id.equals("allthemodium:piglich"); }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void prepare(LivingEntity entity) {
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (!supports(id)) return;
        var mc=Minecraft.getInstance();
        if (!mc.isSameThread() || mc.level!=entity.level() || !(entity instanceof GeoAnimatable animatable)) return;
        var renderer=mc.getEntityRenderDispatcher().getRenderer(entity);
        if (!(renderer instanceof GeoRenderer geo)) return;
        try {
            var model=geo.getGeoModel();
            var baked=model.getBakedModel(model.getModelResource(animatable,geo));
            ResourceLocation texture=geo.getTextureLocation(animatable);
            if (mc.getResourceManager().getResource(texture).isEmpty()) return;
            float sw=1,sh=1;
            if(renderer instanceof GeoScaleAccessor access) {sw=access.ilii$widthScale();sh=access.ilii$heightScale();}
            PoseStack pose=new PoseStack();
            pose.translate(0,.01,0);
            pose.scale(sw*entity.getScale(),sh*entity.getScale(),sw*entity.getScale());
            Matrix4f[] inverse=new Matrix4f[6];
            for(int i=0;i<6;i++) inverse[i]=new Matrix4f();
            List<Vertex> vertices=new ArrayList<>();
            for(GeoBone bone:baked.topLevelBones()) collect(bone,0,pose,inverse,vertices,id);
            if(vertices.isEmpty() || vertices.size()>48000) return;
            if(CAPTURED.size()>256) CAPTURED.clear();
            CAPTURED.put(entity.getId(),new GeoCorpseMesh(texture,vertices));
            com.raiiiden.ragdollified.client.ClientMobTextureCache.cacheTexture(entity.getId(),texture);
            if(Boolean.getBoolean("ilii.ragdoll.qa")) System.out.println("[ILII GEO] captured "+id+" texture="+texture+" vertices="+vertices.size());
        } catch(RuntimeException e) {
            System.err.println("[ILII GEO] Unable to capture "+id+": "+e);
        }
    }
    /** Physics thread reads only immutable copied mesh data, never live Gecko models. */
    public static GeoCorpseMesh capture(ClientRagdoll.SpawnData data,List<PhysicsBody> bodies) {
        GeoCorpseMesh source=CAPTURED.remove(data.originalEntityId);
        if(source==null || bodies.size()<6) return null;
        Matrix4f world=new Matrix4f().translation((float)data.position.x,(float)data.position.y,(float)data.position.z)
            .rotateY((float)java.lang.Math.toRadians(180-data.yRot));
        Matrix4f[] local=new Matrix4f[6];Matrix3f[] normals=new Matrix3f[6];
        Vector3f[] centers=new Vector3f[6],targets=new Vector3f[6];int[] counts=new int[6],mapping={0,1,2,3,4,5};
        for(int i=0;i<6;i++) centers[i]=new Vector3f();
        for(Vertex v:source.vertices){centers[v.part].add(v.position);counts[v.part]++;}
        for(int i=0;i<6;i++) if(counts[i]>0) world.transformPosition(centers[i].div(counts[i]));
        for(int i=0;i<6;i++) {
            var p=new javax.vecmath.Vector3f();var q=new javax.vecmath.Quat4f();
            bodies.get(i).getPosition(p);bodies.get(i).getRotation(q);
            targets[i]=new Vector3f(p.x,p.y,p.z);
            local[i]=new Matrix4f().translationRotate(p.x,p.y,p.z,new Quaternionf(q.x,q.y,q.z,q.w)).invert().mul(world);
            normals[i]=local[i].normal(new Matrix3f());
        }
        // Gecko and vanilla rigs use opposite facing conventions. Match paired
        // limbs by their actual spawn positions, rather than assuming left/front.
        if(data.mobType.startsWith("creeperoverhaul:")) match(new int[]{2,3,4,5},centers,targets,counts,mapping);
        else {match(new int[]{2,3},centers,targets,counts,mapping);match(new int[]{4,5},centers,targets,counts,mapping);}
        List<Vertex> result=new ArrayList<>(source.vertices.size());
        for(Vertex v:source.vertices) {int part=mapping[v.part];result.add(new Vertex(local[part].transformPosition(new Vector3f(v.position)),normals[part].transform(new Vector3f(v.normal)),v.u,v.v,part));}
        return new GeoCorpseMesh(source.texture,result);
    }
    private static void match(int[] parts,Vector3f[] centers,Vector3f[] targets,int[] counts,int[] mapping) {
        for(int part:parts) if(counts[part]==0) return;
        int[] candidate=parts.clone(),best=parts.clone();double[] cost={Double.POSITIVE_INFINITY};
        permutations(parts,candidate,0,centers,targets,best,cost);
        for(int i=0;i<parts.length;i++) mapping[parts[i]]=best[i];
    }
    private static void permutations(int[] source,int[] candidate,int at,Vector3f[] centers,Vector3f[] targets,int[] best,double[] cost) {
        if(at==candidate.length){double total=0;for(int i=0;i<candidate.length;i++)total+=centers[source[i]].distanceSquared(targets[candidate[i]]);if(total<cost[0]){cost[0]=total;System.arraycopy(candidate,0,best,0,candidate.length);}return;}
        for(int i=at;i<candidate.length;i++){int t=candidate[i];candidate[i]=candidate[at];candidate[at]=t;permutations(source,candidate,at+1,centers,targets,best,cost);candidate[at]=candidate[i];candidate[i]=t;}
    }
    public static void clear(){CAPTURED.clear();}
    public static boolean prepared(int entityId){return CAPTURED.containsKey(entityId);}
    private static int part(String name,int parent,String id) {
        String n=name.toLowerCase(Locale.ROOT);
        if(n.equals("head")) return 1;
        if(id.startsWith("creeperoverhaul:")) return switch(n) {
            // Actual RagdollPart indices: hind legs 2/3, front legs (arms) 4/5.
            case "leg4" -> 4; case "leg3" -> 5; case "leg2" -> 2; case "leg1" -> 3;
            default -> parent;
        };
        return switch(n) {case "leftarm" -> 4;case "rightarm" -> 5;case "leftleg_up" -> 2;case "rightleg_up" -> 3;default -> parent;};
    }
    private static void collect(GeoBone bone,int inherited,PoseStack pose,Matrix4f[] inverse,List<Vertex> out,String id) {
        int part=part(bone.getName(),inherited,id);
        pose.pushPose();RenderUtil.prepMatrixForBone(pose,bone);
        if(!bone.isHidden()) for(GeoCube cube:bone.getCubes()) {
            pose.pushPose();RenderUtil.translateToPivotPoint(pose,cube);RenderUtil.rotateMatrixAroundCube(pose,cube);RenderUtil.translateAwayFromPivotPoint(pose,cube);
            Matrix4f local=new Matrix4f(inverse[part]).mul(pose.last().pose());
            Matrix3f normals=local.normal(new Matrix3f());
            for(GeoQuad quad:cube.quads()) if(quad!=null) {
                Vector3f normal=normals.transform(new Vector3f(quad.normal())).normalize();
                RenderUtil.fixInvertedFlatCube(cube,normal);
                for(GeoVertex vertex:quad.vertices()) out.add(new Vertex(local.transformPosition(new Vector3f(vertex.position())),new Vector3f(normal),vertex.texU(),vertex.texV(),part));
            }
            pose.popPose();
        }
        if(!bone.isHidingChildren()) for(GeoBone child:bone.getChildBones()) collect(child,part,pose,inverse,out,id);
        pose.popPose();
    }
    public void render(PoseStack pose,MultiBufferSource buffers,int light,RagdollTransform torso,RagdollTransform[] parts,RagdollTransform limbOnly) {
        VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        Matrix4f[] matrices=new Matrix4f[6];Matrix3f[] normals=new Matrix3f[6];
        for(int i=0;i<6;i++) {
            var p=parts[i];if(p==null || limbOnly!=null && p.partId!=limbOnly.partId) continue;
            matrices[i]=new Matrix4f(pose.last().pose()).translate(p.position.x-torso.position.x,p.position.y-torso.position.y,p.position.z-torso.position.z)
                .rotate(new Quaternionf(p.rotation.x,p.rotation.y,p.rotation.z,p.rotation.w));
            normals[i]=matrices[i].normal(new Matrix3f());
        }
        Vector3f position=new Vector3f(),normal=new Vector3f();
        for(Vertex v:vertices) if(matrices[v.part]!=null) {
            matrices[v.part].transformPosition(v.position,position);normals[v.part].transform(v.normal,normal);
            vc.addVertex(position.x,position.y,position.z,0xffffffff,v.u,v.v,OverlayTexture.NO_OVERLAY,light,normal.x,normal.y,normal.z);
        }
    }
}
