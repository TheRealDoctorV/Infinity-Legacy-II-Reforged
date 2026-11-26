package dk.reforged.workshop;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.util.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

final class ModelViewport {
    int x, y, w, h;
    private float yaw, pitch, zoom, initialYaw = 66;
    boolean dragging;

    ModelViewport() { reset(); }
    void frame(ItemStack stack) {
        initialYaw = com.tacz.guns.api.item.IGun.getIGunOrNull(stack) != null ? 66 : 22;
        reset();
    }

    void reset() {
        yaw = initialYaw;
        pitch = 12;
        zoom = 1;
        dragging = false;
    }
    boolean contains(double px, double py) {
        return px >= x && px < x+w && py >= y && py < y+h;
    }
    void rotate(double dx, double dy) {
        yaw += (float)dx * 1.4f;
        pitch = Math.clamp(pitch + (float)dy, -85, 85);
    }
    void zoom(double wheel) {
        zoom = Math.clamp((float)(zoom * Math.pow(1.15, wheel)), .38f, 3f);
    }

    void draw(GuiGraphics g, ItemStack stack) {
        BenchFinish.drawingBoard(g,x,y,w,h);
        var mc=Minecraft.getInstance();
        var buffers=mc.renderBuffers().bufferSource();
        g.flush();
        g.enableScissor(x+1,y+1,x+w-1,y+h-1);
        var view=RenderSystem.getModelViewStack();
        view.pushMatrix();
        try {
            float scale=Math.min(w*.49f,h*.82f)*zoom;
            view.translate(x+w*.5f,y+h*.5f,180).scale(scale,-scale,scale);
            view.rotate(Axis.XP.rotationDegrees(pitch)).rotate(Axis.YP.rotationDegrees(yaw));
            RenderSystem.applyModelViewMatrix();
            Lighting.setupForFlatItems();
            mc.getItemRenderer().renderStatic(stack,ItemDisplayContext.FIXED,LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,new PoseStack(),buffers,mc.level,0);
            RenderHelper.endBatch(buffers);
        } finally {
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableDepthTest();
            Lighting.setupFor3DItems();
            g.disableScissor();
        }
    }
}
