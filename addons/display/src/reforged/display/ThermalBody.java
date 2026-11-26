package reforged.display;
import com.mojang.blaze3d.vertex.*;
import com.tacz.guns.client.renderer.scope.ScopeThermalRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Mirror the vertices of an already-visible custom body into TaCZ's depth-tested heat target. */
public final class ThermalBody {
    private ThermalBody() {}
    private enum Sink implements VertexConsumer {
        INSTANCE;
        public VertexConsumer addVertex(float x,float y,float z){return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv(float u,float v){return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
        public VertexConsumer setNormal(float x,float y,float z){return this;}
    }
    private static final MultiBufferSource DISCARD = material -> Sink.INSTANCE;
    private static final RenderType BODY = RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath("reforged_display","textures/thermal_body.png"));
    public static VertexConsumer mask(LivingEntity entity) {
        var player = Minecraft.getInstance().player;
        if (player == null || entity.isInvisibleTo(player)) return null;
        var heat = ScopeThermalRenderer.wrap(DISCARD, entity);
        return heat == DISCARD ? null : heat.getBuffer(BODY);
    }
    public static MultiBufferSource include(MultiBufferSource nativeBuffers, LivingEntity entity) {
        var mask = mask(entity);
        if (mask == null) return nativeBuffers;
        return material -> VertexMultiConsumer.create(nativeBuffers.getBuffer(material), mask);
    }
}
