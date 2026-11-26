package reforged.fit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.*;

public final class ModelPlacement implements AutoCloseable {
    // Refit previews and PiP can render the same stack several times in the same frame.
    // The component snapshot is copy-on-write, so changing an attachment invalidates it immediately.
    private record Cached(DataComponentPatch data,List<FitRules.Placement> moves) {}
    private static final Map<ItemStack,Cached> recent=new IdentityHashMap<>();
    private static long lastEpoch;
    public static List<FitRules.Placement> forStack(ItemStack stack) {
        long epoch=System.nanoTime()/50_000_000L;
        if(epoch!=lastEpoch || recent.size()>512) {
            recent.clear();
            lastEpoch=epoch;
        }
        var data=stack.getComponentsPatch();
        var cached=recent.get(stack);
        if(cached!=null && data.equals(cached.data))return cached.moves;
        var moves=FitRules.placements(stack);
        recent.put(stack,new Cached(data,moves));
        return moves;
    }
    private record Saved(BedrockPart node,float x,float y,float z) {
        Saved(BedrockPart n) {this(n,n.x,n.y,n.z);}
        void restore() {node.setPos(x,y,z);}
    }
    private final BedrockGunModel model;
    private final List<Saved> saved = new ArrayList<>();
    public ModelPlacement(BedrockGunModel model) {this.model=model;}

    private static final ModelPart.Cube CUBE = new ModelPart.Cube(0,0,-.5f,-.5f,-.5f,1,1,1,0,0,0,false,4,2,EnumSet.allOf(Direction.class));
    private static final ResourceLocation SUPPORT_TEXTURE = ResourceLocation.withDefaultNamespace("textures/block/iron_block.png");
    private static Vector3f vector(FitRules.Delta d) {return new Vector3f(d.x(),d.y(),d.z());}
    private static List<BedrockPart> parents(BedrockPart part) {
        var list=new ArrayList<BedrockPart>();
        for(var p=part.getParent();p!=null;p=p.getParent())list.add(p);
        Collections.reverse(list);
        return list;
    }
    public void apply(FitRules.Placement move,PoseStack pose,MultiBufferSource buffers,int light,int overlay,float alpha) {
        var part=model.getNode(move.slot().name().toLowerCase(Locale.ROOT)+"_pos");
        if(part==null)return;
        var chain=parents(part);
        var neutral=new Quaternionf();
        for(var parent:chain)neutral.rotateZYX(parent.getInitRotZ(),parent.getInitRotY(),parent.getInitRotX());
        neutral.invert();
        var offset=neutral.transform(vector(move.delta()));
        if(move.support()!=null && offset.lengthSquared()>.000001f) {
            var start=neutral.transform(vector(move.support().start()));
            pose.pushPose();
            try {
                for(var parent:chain)parent.translateAndRotateAndScale(pose);
                pose.translate(part.offsetX + (part.x+start.x+offset.x*.5f)/16,
                               part.offsetY + (part.y+start.y+offset.y*.5f)/16,
                               part.offsetZ + (part.z+start.z+offset.z*.5f)/16);
                pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0,0,1),new Vector3f(offset).normalize()));
                pose.scale(move.support().width(),move.support().height(),offset.length()+.03f);
                int tint=(Math.clamp(Math.round(255*alpha),0,255)<<24)|0x404343;
                var material=alpha<1f?RenderType.entityTranslucent(SUPPORT_TEXTURE):RenderType.entityCutout(SUPPORT_TEXTURE);
                CUBE.compile(pose.last(),buffers.getBuffer(material),light,overlay,tint);
            } finally {pose.popPose();}
        }
        saved.add(new Saved(part));
        part.setPos(part.x+offset.x,part.y+offset.y,part.z+offset.z);
    }
    @Override public void close() {
        for(int i=saved.size()-1;i>=0;i--)saved.get(i).restore();
    }
}
