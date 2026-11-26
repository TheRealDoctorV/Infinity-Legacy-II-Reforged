package reforged.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.*;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class HandPose {
    private record Grip(float x,float y,float z,float sideways,float rake,float width) {}
    private static final Map<ResourceLocation,Grip> grips=new HashMap<>();
    private record Envelope(String bone,float[] boxes) {}
    private static final Map<ResourceLocation,Map<ResourceLocation,Envelope>> envelopes=new HashMap<>();
    private record FineFit(Vector3f wrist,Vector3f wideWrist,Vector3f slimClearance,Vector3f wideClearance) {}
    private static final Map<ResourceLocation,Map<ResourceLocation,Map<ResourceLocation,FineFit>>> fineFits=new HashMap<>();
    private static final ResourceLocation EMPTY=ResourceLocation.withDefaultNamespace("air");
    private static final ResourceLocation AK12_2014=ResourceLocation.parse("ccrp:ak12_2014");
    private static final ResourceLocation CLASSIC_SHIFT=ResourceLocation.parse("classicr:grip_shift");
    private static final float HALF_TURN=(float)Math.PI;
    static {
        for(var r:rows("hand-grips.tsv"))
            grips.put(ResourceLocation.parse(r[0]),new Grip(value(r,1),value(r,2),value(r,3),value(r,4),value(r,5),value(r,6)));
        for(var r:rows("hand-fit.tsv")){
            var fit=new FineFit(point(r,3),point(r,6),point(r,9),point(r,12));
            fineFits.computeIfAbsent(ResourceLocation.parse(r[0]),unused->new HashMap<>())
                    .computeIfAbsent(ResourceLocation.parse(r[1]),unused->new HashMap<>())
                    .put(r[2].equals("-")?EMPTY:ResourceLocation.parse(r[2]),fit);
        }
        var shapes=new ArrayList<Envelope>();
        for(var r:rows("hand-mag-shapes.tsv")){
            float[] boxes=new float[r.length-2];
            for(int i=0;i<boxes.length;i++)boxes[i]=value(r,i+2);
            shapes.add(new Envelope(r[1],boxes));
        }
        for(var r:rows("hand-mag-states.tsv"))
            envelopes.computeIfAbsent(ResourceLocation.parse(r[0]),unused->new HashMap<>())
                .put(r[1].equals("-")?EMPTY:ResourceLocation.parse(r[1]),shapes.get(Integer.parseInt(r[2])));

    }
    private static Vector3f point(String[] row,int i){return new Vector3f(value(row,i),value(row,i+1),value(row,i+2));}
    static boolean hasGrip(ResourceLocation id) { return grips.containsKey(id); }
    static Vector3f gripContact(ResourceLocation id) {
        var profile=grips.get(id);
        return new Vector3f(profile.x+profile.width,profile.y,profile.z).div(16f);
    }
    private static float value(String[] row,int i){return Float.parseFloat(row[i]);}
    private static List<String[]> rows(String file) {
        try(var reader=new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(HandPose.class.getResourceAsStream("/"+file)),StandardCharsets.UTF_8))){
            return reader.lines().map(row->row.split("\t")).toList();
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    private static void transform(BedrockPart part,PoseStack stack) {
        if(part.getParent()!=null)transform(part.getParent(),stack);
        part.translateAndRotateAndScale(stack);
    }
    private static boolean freeHand(LocalPlayer player, ItemStack gun) {
        var op=IGunOperator.fromLivingEntity(player);
        var local=IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder();
        if(local.clientReloadStarting||op.getSynReloadState().getStateType().isReloading()||op.getSynIsBolting()
                ||op.getSynMeleeCoolDown()>0)return true;
        var display=TimelessAPI.getGunDisplay(gun).orElse(null);
        if(display==null||display.getAnimationStateMachine()==null)return false;
        var animations=display.getAnimationStateMachine().getAnimationController();
        for(var track:animations.getUpdatingTrackArray()){
            var run=animations.getAnimation(track);
            if(run==null||!run.isRunning()||run.getAnimation()==null)continue;
            String name=run.getAnimation().name;
            if(name.contains("reload")||name.contains("inspect")||
                (!name.startsWith("static") && (name.equals("bolt")||name.startsWith("bolt_action")))||name.contains("melee"))return true;
        }
        return false;
    }
    // Test short sections of the Minecraft sleeve against the visible magazine in its own bone frame.
    // A single box around the whole arm would also enclose the empty space beside the wrist.
    private static float wristSearchWeight(int y) { return Math.max(0f, Math.min(y / 6f, (11f - y) / 5f)); }
    private static float overlap(Matrix4f arm,
                                 Vector3f palm,boolean slim,float[] boxes,Vector3f offset) {
        float halfWidth=slim?1.90f:2.40f;
        float ex=Math.abs(arm.m00())*halfWidth+Math.abs(arm.m10())+Math.abs(arm.m20())*2.40f;
        float ey=Math.abs(arm.m01())*halfWidth+Math.abs(arm.m11())+Math.abs(arm.m21())*2.40f;
        float ez=Math.abs(arm.m02())*halfWidth+Math.abs(arm.m12())+Math.abs(arm.m22())*2.40f;
        var center=new Vector3f();
        float worst=0;
        for(int segment=0;segment<6;segment++){
            arm.transformPosition(palm.x,(2*segment+1)/16f,0,center).mul(16);
            float f0=wristSearchWeight(2*segment),f1=wristSearchWeight(2*segment+2);
            center.fma((f0+f1)*.5f,offset);
            float spread=Math.abs(f1-f0)*.5f;
            float rx=ex+spread*Math.abs(offset.x),ry=ey+spread*Math.abs(offset.y),rz=ez+spread*Math.abs(offset.z);
            for(int i=0;i<boxes.length;i+=6){
                float x=Math.min(center.x+rx-boxes[i],boxes[i+3]-center.x+rx);
                float y=Math.min(center.y+ry-boxes[i+1],boxes[i+4]-center.y+ry);
                float z=Math.min(center.z+rz-boxes[i+2],boxes[i+5]-center.z+rz);
                worst=Math.max(worst,Math.min(x,Math.min(y,z)));
            }
        }
        return worst;
    }
    // The skin is one cuboid. Rotate about the authored shoulder and adjust length
    // only along the arm, so both endpoints coincide without widening the sleeve.
    private static Matrix4f reach(Vector3f shoulder,float neutralLength,Vector3f direction){
        float length=direction.length();
        var turn=new Quaternionf().rotationTo(0,1,0,direction.x/length,direction.y/length,direction.z/length);
        return new Matrix4f().translation(shoulder).rotate(turn).scale(1,length/neutralLength,1)
                .translate(-shoulder.x,-shoulder.y,-shoulder.z);
    }
    // Try small detours from the stock pose, nearest first. Each direction is in mount
    // coordinates, so the hand still follows the pack's animation when the model turns.
    private static final float[][] DETOURS = {
        {1,0,0}, {0,1,0}, {0,0,-1}, {0,0,1}, {.7071f,0,-.7071f}, {.7071f,.7071f,0},
        {0,.7071f,-.7071f}, {.5774f,.5774f,-.5774f}
    };
    private static void clearMagazine(Vector3f bend, Matrix4f arm, Matrix4f mountToMag,
                                      float centerX, boolean slim, float[] boxes, Vector3f handInMag, float maxOffset) {
        var candidate = new Vector3f();
        var inMag = new Vector3f();
        mountToMag.transformDirection(bend, inMag);
        if (SleeveClearance.fits(arm, centerX, slim, boxes, inMag, handInMag)) return;
        for (float step = .75f; step <= maxOffset * 2; step += .75f) {
            for (float[] direction : DETOURS) {
                candidate.set(direction[0],direction[1],direction[2]).mul(step).add(bend);
                if (candidate.lengthSquared() > maxOffset * maxOffset) continue;
                mountToMag.transformDirection(candidate, inMag);
                if (SleeveClearance.fits(arm, centerX, slim, boxes, inMag, handInMag)) {
                    bend.set(candidate);
                    return;
                }
            }
        }
    }
    private static final int[] HEIGHT_ORDER={0,1,-1,2,-2};
    // The server can replace the held stack on every shot. Only the loadout identifies this pose.
    private static LocalPlayer owner;
    private static int slot;
    private static ResourceLocation lastGun, lastGrip, lastMag;
    private static double lastTime;
    private static float weight;
    private static Vector3f restingPalm, contact;
    private static HandCurve restingCurve;
    private static float smooth(float progress) {
        float t=Math.clamp(progress,0f,1f);
        return t*t*(3f-2f*t);
    }
    static HandCurve carry(HandCurve resting,Vector3f from,Vector3f current){
        if(resting==null||from==null)return null;
        float influence=1f-smooth(current.distance(from)/7f);
        return influence<=0?null:new HandCurve(new Vector3f(resting.elbow()).mul(influence),
                new Vector3f(resting.hand()).mul(influence));
    }
    private static void updateLoadout(LocalPlayer player,int renderedSlot,ResourceLocation id,ResourceLocation grip,ResourceLocation mag,double now) {
        if(owner!=player || slot!=renderedSlot || !id.equals(lastGun)
                || !grip.equals(lastGrip) || !mag.equals(lastMag) || now+1<lastTime){
            owner=player;slot=renderedSlot;lastGun=id;lastGrip=grip;lastMag=mag;
            weight=1;restingPalm=null;restingCurve=null;contact=null;lastTime=now-1;
        }
    }
    public static PoseStack apply(PoseStack input,BedrockGunModel model) {
        var mc=Minecraft.getInstance();
        var player=mc.player;
        var gun=model.getCurrentGunItem();
        if(player==null||gun==null||gun.isEmpty())return input;
        var held=player.getMainHandItem();
        var api=IGun.getIGunOrNull(gun);
        var heldApi=IGun.getIGunOrNull(held);
        if(api==null)return input;
        var mounted=model.getCurrentAttachmentItem().get(AttachmentType.GRIP);
        var attachment=mounted==null?null:IAttachment.getIAttachmentOrNull(mounted);
        if(attachment==null)return input;
        var gripId=attachment.getAttachmentId(mounted);
        var profile=grips.get(gripId);
        var left=model.getNode("lefthand_pos");
        var grip=model.getNode("grip_pos");
        if(profile==null||left==null||grip==null)return input;
        var gunId=api.getGunId(gun);
        boolean current=heldApi!=null && gunId.equals(heldApi.getGunId(held))
                && gripId.equals(heldApi.getAttachmentId(held,AttachmentType.GRIP));
        // During a hotbar switch TaCZ finishes drawing the old model after the inventory has changed.
        if(!current && !(owner==player && gunId.equals(lastGun) && gripId.equals(lastGrip)))return input;
        var mag=model.getCurrentAttachmentItem().get(AttachmentType.EXTENDED_MAG);
        var magItem=mag==null?null:IAttachment.getIAttachmentOrNull(mag);
        var magId=magItem==null?EMPTY:magItem.getAttachmentId(mag);
        var hostShapes=envelopes.get(api.getGunId(gun));
        var envelope=hostShapes==null?null:hostShapes.get(magId);
        var handFrame=new PoseStack();
        var mountFrame=new PoseStack();
        transform(left,handFrame);
        transform(grip,mountFrame);
        // Work in animated grip coordinates. Attachment Fit has already applied its magazine-dependent move here.
        var handAtMount=new Matrix4f(mountFrame.last().pose()).invert().mul(handFrame.last().pose()).rotateZ(HALF_TURN);
        var scale=handAtMount.getScale(new Vector3f());
        if(!scale.isFinite()||Math.min(scale.x,Math.min(scale.y,scale.z))<.001f)return input;
        // Use the proximal end of the actual animated arm as its pivot.
        boolean slim=player.getSkin().model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        var palm=new Vector3f(slim?5.5f:6f,11f,0).div(16);
        double now=player.tickCount+mc.getTimer().getGameTimeDeltaPartialTick(false);
        updateLoadout(player,current?player.getInventory().selected:slot,gunId,gripId,magId,now);
        float elapsed=(float)Math.max(0,now-lastTime);
        lastTime=Math.max(lastTime,now);
        var nativePalm=handAtMount.transformPosition(new Vector3f(palm)).mul(16);
        if(freeHand(player,gun)){
            if(restingCurve!=null){
                // Carry the last correction with the animated arm as it leaves the grip.
                // A reload flag can precede the first keyframe by several frames.
                float travel=nativePalm.distance(restingPalm);
                float influence=1f-smooth(travel/7f);
                weight=influence;
                HandCurve.pending=carry(restingCurve,restingPalm,nativePalm);
            }
            return input;
        }
        weight=Math.min(1f,weight+elapsed/4f);
        float w=smooth(weight);
        var target=new Vector3f(profile.x+profile.width+.15f*scale.x,profile.y,profile.z).div(16);
        // The baked 6L2 magazine sits close to the short handle on this model.
        if(AK12_2014.equals(api.getGunId(gun)) && CLASSIC_SHIFT.equals(gripId) && magId.equals(EMPTY))
            target.x+=2.1f/16;
        Matrix4f inMagazine=null;
        if(envelope!=null){
            var node=model.getNode(envelope.bone);
            if(node!=null){
                var frame=new PoseStack();
                transform(node,frame);
                if(Math.abs(frame.last().pose().determinant())>.00001f)
                    inMagazine=new Matrix4f(frame.last().pose()).invert().mul(mountFrame.last().pose());
            }
        }
        var shoulder=new Vector3f(palm.x,0,0);
        var toArm=new Matrix4f(handAtMount).invert();
        var nativeInMagazine=inMagazine==null?null:new Matrix4f(inMagazine).mul(handAtMount);
        var best=new Vector3f();
        float bestOverlap=Float.POSITIVE_INFINITY;
        // Search along the handle and around its outside face. All candidates share one shoulder.
        var bendOnMount=new Vector3f();
        var magazineOffset=new Vector3f();
        for(int step=0;step<=18 && bestOverlap>.001f;step++){
            // Keep the stock upper-arm origin. Only the middle of the sleeve needs clearance.
            bendOnMount.set(step*.45f,step*.09f,0);
            if(inMagazine!=null){
                inMagazine.transformDirection(bendOnMount,magazineOffset);
            }
            for(int approach=0;approach<3 && bestOverlap>.001f;approach++){
                for(int height:HEIGHT_ORDER){
                    float along=height*Math.min(.55f,profile.y*.22f);
                    var tip=new Vector3f(target).add((approach*.4f+profile.sideways*along)/16f,
                        along/16f,(profile.rake*along-approach*.25f)/16f);
                    toArm.transformPosition(tip).sub(shoulder);
                    if(!tip.isFinite()||tip.lengthSquared()<1e-6f)continue;
                    float score=0;
                    if(nativeInMagazine!=null){
                        var arm=new Matrix4f(nativeInMagazine).mul(reach(shoulder,palm.y,tip));
                        score=overlap(arm,palm,slim,envelope.boxes,magazineOffset);
                    }
                    if(score<bestOverlap){bestOverlap=score;best.set(tip);}
                    if(score<=.001f)break;
                }
            }
        }
        if(!Float.isFinite(bestOverlap))return input;
        var gunFits=fineFits.get(api.getGunId(gun));
        var gripFits=gunFits==null?null:gunFits.get(gripId);
        var fit=gripFits==null?null:gripFits.get(magId);
        if (fit != null)
            best.add(toArm.transformDirection(new Vector3f(slim ? fit.wrist : fit.wideWrist).div(16)));
        // Keep the selected contact point in grip coordinates while the arm and gun animate independently.
        if(contact==null){
            contact=handAtMount.transformPosition(new Vector3f(best).add(shoulder));
        }else{
            toArm.transformPosition(contact,best).sub(shoulder);
        }
        // All displacements are relative to the animated stock arm. Returning its original
        // pose leaves even the four corners of the shoulder in exactly the same place.
        var handShift = new Vector3f(best).sub(0, palm.y, 0).mul(16f);
        var elbowAtMount = new Vector3f();
        if (fit != null) {
            elbowAtMount.set(slim ? fit.slimClearance : fit.wideClearance);
        } else if (nativeInMagazine != null) {
            var handInMag = nativeInMagazine.transformDirection(new Vector3f(handShift));
            float length = handAtMount.transformDirection(new Vector3f(best)).length() * 12f / palm.y;
            clearMagazine(elbowAtMount, nativeInMagazine, inMagazine, palm.x, slim,
                    envelope.boxes, handInMag, Math.min(5f, length * .18f));
        }
        Vector3f elbowShift = toArm.transformDirection(elbowAtMount);
        restingPalm=nativePalm;
        HandCurve.pending=new HandCurve(elbowShift.mul(w),handShift.mul(w));
        restingCurve=HandCurve.pending;
        return input;
    }
}

