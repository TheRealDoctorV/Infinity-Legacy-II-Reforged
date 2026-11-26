package reforged.refit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.animation.screen.RefitTransform;
import net.minecraft.world.item.ItemStack;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.Locale;
import java.util.Map;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Fits the assembled model within the refit screen using its visible, posed geometry. */
public final class PreviewFrame {
    private PreviewFrame() {}
    private static final Map<BedrockPart,Bounds> boxes=new WeakHashMap<>();
    private static final PoseStack.Pose unitPose=new PoseStack().last();
    private static final Matrix4f view=new Matrix4f(), modelView=new Matrix4f();
    private static final Vector3f point=new Vector3f();
    private static Object screen;
    private static float distance,panX,panY,left,right,bottom,top,near,fx,fy;
    private static int frames,parts;
    private static boolean sampling,selectedPart,skipPart,needsFit;
    private static ItemStack held;
    private static AttachmentType focus;
    private static final ArrayList<Piece> pieces=new ArrayList<>();
    private static int[] queue=new int[64];
    public static boolean begin(PoseStack stack,ItemStack gun) {
        var current=Minecraft.getInstance().screen;
        if(!(current instanceof GunRefitScreen)) {
            screen=null;distance=0;sampling=false;return false;
        }
        held=gun;focus=RefitTransform.getCurrentTransformType();
        // Lenses and laser beams have virtual geometry far outside the item.
        // These slots use their authored close-up camera.
        if(focus!=AttachmentType.NONE && !physicalSlot(focus)){
            screen=null;distance=panX=panY=0;sampling=false;return false;
        }
        if(current!=screen){screen=current;distance=0;panX=0;panY=0;frames=0;}
        view.set(RenderSystem.getModelViewMatrix());
        stack.pushPose();
        if(distance!=0||panX!=0||panY!=0){
            view.invert(modelView).transformDirection(point.set(panX,panY,-distance));
            var basis=stack.last().pose();
            basis.m30(basis.m30()+point.x).m31(basis.m31()+point.y).m32(basis.m32()+point.z);
        }
        sampling=(frames++%3)==0;
        if(sampling){
            var projection=RenderSystem.getProjectionMatrix();
            fx=Math.abs(projection.m00())/.88f;
            fy=Math.abs(projection.m11())/.72f;
            left=bottom=near=Float.NEGATIVE_INFINITY;
            right=top=Float.POSITIVE_INFINITY;
            parts=0;selectedPart=false;skipPart=false;needsFit=false;
        }
        return true;
    }
    private static boolean physicalSlot(AttachmentType type){
        return type==AttachmentType.MUZZLE || type==AttachmentType.GRIP
            || type==AttachmentType.STOCK || type==AttachmentType.EXTENDED_MAG;
    }
    public static int enterAttachment(ItemStack part){
        int previous=(selectedPart?1:0)|(skipPart?2:0);
        selectedPart=false;skipPart=false;
        if(sampling&&!part.isEmpty()){
            var gun=IGun.getIGunOrNull(held);
            var attachment=com.tacz.guns.api.item.IAttachment.getIAttachmentOrNull(part);
            if(gun!=null&&attachment!=null){
                skipPart=!physicalSlot(attachment.getType(part));
                selectedPart=!skipPart && (focus==AttachmentType.NONE || attachment.getAttachmentId(part).equals(gun.getAttachmentId(held,focus)));
            }
        }
        return previous;
    }
    public static void leaveAttachment(int previous){selectedPart=(previous&1)!=0;skipPart=(previous&2)!=0;}
    public static boolean isSampling(){return sampling;}
    public static void capture(BedrockPart part,PoseStack.Pose pose) {
        if(skipPart||part.cubes.isEmpty())return;
        var bounds=boxes.computeIfAbsent(part,Bounds::measure);
        if(!bounds.body)return;
        view.mul(pose.pose(),modelView);
        if(parts==pieces.size())pieces.add(new Piece());
        var piece=pieces.get(parts++);
        piece.reset(selectedPart);
        // All eight corners bound the projected silhouette, including the nearest corner.
        for(int i=0;i<8;i++){
            modelView.transformPosition(point.set((i&1)==0?bounds.x0:bounds.x1,
                (i&2)==0?bounds.y0:bounds.y1,(i&4)==0?bounds.z0:bounds.z1));
            float z=point.z+distance;
            float x=point.x-panX,y=point.y-panY;
            piece.include(x,y,z);
            // Fit a selected attachment only when part of it would actually be clipped.
            if(selectedPart)needsFit|=z>-.10f || Math.abs(x)*fx*.88f>-.98f*z || Math.abs(y)*fy*.72f>-.95f*z;
        }
    }
    // Model packs also draw helper geometry and hide animated parts far outside the
    // visible gun. Follow the parts touching the selected attachment on this frame.
    private static void collectAssembly(){
        if(queue.length<parts)queue=new int[Math.max(parts,queue.length*2)];
        int tail=0;
        for(int i=0;i<parts;i++)if(pieces.get(i).joined)queue[tail++]=i;
        for(int head=0;head<tail;head++){
            var p=pieces.get(queue[head]);
            left=Math.max(left,p.left);right=Math.min(right,p.right);
            bottom=Math.max(bottom,p.bottom);top=Math.min(top,p.top);near=Math.max(near,p.maxZ+.10f);
            for(int i=0;i<parts;i++){
                var other=pieces.get(i);
                if(!other.joined&&p.touches(other)){other.joined=true;queue[tail++]=i;}
            }
        }
    }
    private static final class Piece {
        float minX,minY,minZ,maxX,maxY,maxZ,left,right,bottom,top;
        boolean joined;
        void reset(boolean selected){
            joined=selected;
            minX=minY=minZ=right=top=Float.POSITIVE_INFINITY;
            maxX=maxY=maxZ=left=bottom=Float.NEGATIVE_INFINITY;
        }
        void include(float x,float y,float z){
            minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);
            minZ=Math.min(minZ,z);maxZ=Math.max(maxZ,z);
            left=Math.max(left,z/fx-x);right=Math.min(right,-z/fx-x);
            bottom=Math.max(bottom,z/fy-y);top=Math.min(top,-z/fy-y);
        }
        boolean touches(Piece p){
            // About three Bedrock model pixels, allowing for the small gap at a mount.
            float gap=.19f;
            return minX<=p.maxX+gap&&maxX>=p.minX-gap&&minY<=p.maxY+gap&&maxY>=p.minY-gap&&minZ<=p.maxZ+gap&&maxZ>=p.minZ-gap;
        }
    }
    public static void end(PoseStack stack){
        stack.popPose();
        if(sampling&&needsFit)collectAssembly();
        if(sampling&&(!needsFit||!Float.isFinite(near))){
            distance=panX=panY=0;
        }else if(sampling&&parts>0){
            // Shift an off-centre assembly into frame before increasing camera distance.
            float target=Math.max(0,Math.max(near,Math.max((left-right)*fx*.5f,(bottom-top)*fy*.5f)));
            distance=target>=distance?target:Math.max(target,distance-.18f);
            panX=closestToZero(left-distance/fx,right+distance/fx);
            panY=closestToZero(bottom-distance/fy,top+distance/fy);
            // A physically detached helper can still intersect an enclosing box.
            // Prefer the pack's camera when it would require a multi-block jump.
            if(!Float.isFinite(distance+panX+panY)||distance>4f||Math.abs(panX)>3f||Math.abs(panY)>3f)
                distance=panX=panY=0;
        }
        sampling=false;
    }
    private static float closestToZero(float low,float high){
        return low>high?(low+high)*.5f:Math.max(low,Math.min(high,0f));
    }
    private static final class Bounds implements VertexConsumer {
        float x0=Float.POSITIVE_INFINITY,y0=x0,z0=x0;
        float x1=Float.NEGATIVE_INFINITY,y1=x1,z1=x1;
        boolean body;
        private float minFaceX,minFaceY,minFaceZ,maxFaceX,maxFaceY,maxFaceZ;
        private int faceVertices;
        static Bounds measure(BedrockPart part){
            var box=new Bounds();
            for(var p=part;p!=null;p=p.getParent()){
                String name=p.name.toLowerCase(Locale.ROOT);
                if(name.equals("lefthand_pos")||name.equals("righthand_pos")||name.contains("reticle")||name.contains("division")||name.startsWith("laser_beam"))return box;
            }
            for(var cube:part.cubes)cube.compile(unitPose,box,0,0,1,1,1,1);
            box.body=Float.isFinite(box.x0);
            return box;
        }
        public VertexConsumer addVertex(float x,float y,float z){
            // TaCZ emits four copies of a placeholder vertex for every absent face.
            // Those points can be far outside the mesh, yet never produce a pixel.
            if(faceVertices==0){minFaceX=maxFaceX=x;minFaceY=maxFaceY=y;minFaceZ=maxFaceZ=z;}
            else{
                minFaceX=Math.min(minFaceX,x);maxFaceX=Math.max(maxFaceX,x);
                minFaceY=Math.min(minFaceY,y);maxFaceY=Math.max(maxFaceY,y);
                minFaceZ=Math.min(minFaceZ,z);maxFaceZ=Math.max(maxFaceZ,z);
            }
            if(++faceVertices==4){
                if(minFaceX!=maxFaceX || minFaceY!=maxFaceY || minFaceZ!=maxFaceZ){
                    x0=Math.min(x0,minFaceX);y0=Math.min(y0,minFaceY);z0=Math.min(z0,minFaceZ);
                    x1=Math.max(x1,maxFaceX);y1=Math.max(y1,maxFaceY);z1=Math.max(z1,maxFaceZ);
                }
                faceVertices=0;
            }
            return this;
        }
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv(float u,float v){return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
        public VertexConsumer setNormal(float x,float y,float z){return this;}
    }
}
