package reforged.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.WeakHashMap;

/** The player mesh is drawn before the held item. Keep only the last completed
 * render's arm-local displacement, so camera movement never moves the wrist. */
public final class PlayerSupportPose {
    private static final ResourceLocation TEC_9=ResourceLocation.parse("classicr:tec_9");
    private static final ResourceLocation VERTICAL_GRIP=ResourceLocation.parse("tacz:grip_vertical_military");
    private static final ResourceLocation DRUM=ResourceLocation.parse("tacz:light_extended_mag_3");

    private static final class History {
        ResourceLocation gun, grip, mag;
        int tick;
        HandCurve curve, restingCurve;
        Vector3f restingPalm;
    }
    private static final WeakHashMap<AbstractClientPlayer,History> poses=new WeakHashMap<>();
    public static PlayerSupportPose drawing;
    public final PlayerModel<?> model;
    public ModelPart armorArm;
    private final History state;
    private final boolean release;
    private final ItemStack heldStack;
    public boolean holds(ItemStack stack) { return ItemStack.isSameItemSameComponents(heldStack, stack); }
    private final ResourceLocation grip;
    private final Vector3f down;
    private Matrix4f inverseArm;
    private Vector3f handCenter;
    private boolean measured;

    private PlayerSupportPose(PlayerModel<?> model, History state, ResourceLocation grip, PoseStack root, ItemStack heldStack, boolean release) {
        this.release=release;
        this.heldStack = heldStack;
        this.model=model;this.state=state;this.grip=grip;
        this.down=root.last().pose().transformDirection(new Vector3f(0,-1,0));
    }
    public static PlayerSupportPose begin(AbstractClientPlayer player,PlayerModel<?> model,PoseStack root) {
        var stack=player.getMainHandItem();var api=IGun.getIGunOrNull(stack);
        if(api==null || player.getMainArm()!=HumanoidArm.RIGHT || player.isSpectator()
                || player.isSleeping() || player.isFallFlying() || player.isSwimming()) {
            poses.remove(player);return null;
        }
        var op=IGunOperator.fromLivingEntity(player);
        boolean release=op.getSynReloadState().getStateType().isReloading() || op.getSynIsBolting()
                || op.getSynMeleeCoolDown()>0;
        var grip=api.getAttachmentId(stack,AttachmentType.GRIP);
        if(!HandPose.hasGrip(grip)){poses.remove(player);return null;}
        var id=api.getGunId(stack);var mag=api.getAttachmentId(stack,AttachmentType.EXTENDED_MAG);
        var state=poses.computeIfAbsent(player,unused->new History());
        if(player.tickCount-state.tick>2 || !id.equals(state.gun) || !grip.equals(state.grip)
                || !mag.equals(state.mag)){
            state.curve=null;state.restingPalm=null;state.restingCurve=null;
        }
        state.gun=id;state.grip=grip;state.mag=mag;state.tick=player.tickCount;
        return new PlayerSupportPose(model,state,grip,root,stack,release);
    }
    public HandCurve arm(ModelPart part,PoseStack.Pose pose,ModelPart.Cube cube) {
        if(part==model.leftArm && Math.abs(cube.maxY-cube.minY-12)<.01f){
            var frame=pose.pose();
            if(Math.abs(frame.determinant())>1e-6f){
                inverseArm=new Matrix4f(frame).invert();
                handCenter=new Vector3f((cube.minX+cube.maxX)/2,cube.minY+11,(cube.minZ+cube.maxZ)/2);
            }
        }
        return state.curve;
    }
    public void mount(PoseStack pose,ItemDisplayContext context,ResourceLocation mounted) {
        if(context!=ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || inverseArm==null || !grip.equals(mounted))return;
        // Compare the native wrist to its resting position in the attachment's animated frame.
        var localGrip=new Matrix4f(inverseArm).mul(pose.last().pose());
        if(Math.abs(localGrip.determinant())<1e-6f)return;
        var nativePalm=localGrip.invert().transformPosition(new Vector3f(handCenter).div(16)).mul(16);
        if(release){
            measured=true;
            state.curve=HandPose.carry(state.restingCurve,state.restingPalm,nativePalm);
            return;
        }
        state.restingPalm=nativePalm;
        Vector3f contact=HandPose.gripContact(grip);
        pose.last().pose().transformPosition(contact);
        inverseArm.transformPosition(contact).mul(16f).sub(handCenter);
        if(!contact.isFinite() || contact.lengthSquared()>24f*24f)return;
        // Let the standard pose handle a palm already on the grip.
        measured=true;
        if(contact.lengthSquared()<1f){state.curve=null;state.restingCurve=null;return;}
        var hand=new Vector3f(contact);
        var reach=new Vector3f(hand).add(0,11,0);
        if(reach.lengthSquared()>15f*15f)hand.set(reach.normalize(15f)).sub(0,11,0);
        var elbow=new Vector3f(hand).mul(.38f);
        // Keep the shoulder fixed and let the elbow hang a little below a long reach.
        var axis=new Vector3f(hand).add(0,11,0).normalize();
        var lower=inverseArm.transformDirection(new Vector3f(down));
        lower.fma(-lower.dot(axis),axis);
        float drop=Math.min(1.25f,hand.length()*.18f);
        // The TEC-9 drum and vertical grip leave the stock support arm nearly straight.
        if(TEC_9.equals(state.gun) && VERTICAL_GRIP.equals(grip) && DRUM.equals(state.mag))
            drop+=Math.min(1.5f,hand.length()*.3f);
        if(lower.lengthSquared()>.0001f)elbow.add(lower.normalize(drop));
        state.restingCurve=state.curve=new HandCurve(elbow,hand);
    }
    public void finish(){if(!measured)state.curve=null;}
}

