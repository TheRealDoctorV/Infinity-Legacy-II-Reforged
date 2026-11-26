package dk.reforged.arsenal.client;

import dk.reforged.arsenal.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.joml.Quaternionf;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.client.render.ProjectilePose;
import ua.zentix.incoming.guidance.FlightController;
import ua.zentix.incoming.nuclear.IcbmArrival;

/** Draw only a compact body; the native trajectory, clocks, reentry glow and wake are authoritative. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class TacticalArrivals {
    public static boolean visible(IcbmArrival path,double now,boolean head) {
        return head&&TacticalRegistry.tactical(path.geometry().yieldKt())&&now>=path.start()&&now<path.end();
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){TacticalVisuals.clear();}
    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
        var tracks=ClientNuclear.approaches();double server=tracks.time(partial),local=tracks.local(partial);
        var pose=e.getPoseStack();var eye=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();boolean drawn=false;
        for(var entry:tracks.entries()) {
            var path=entry.path;double now=entry.time(server,local);
            if(!visible(path,now,entry.head()))continue;
            var at=path.at(now);var delta=at.subtract(eye);
            // Outside normal world depth range Incoming's native reentry glow remains responsible for far visibility.
            if(delta.lengthSqr()>1024*1024)continue;
            float[] angles=FlightController.anglesTo(net.minecraft.world.phys.Vec3.ZERO,path.velocity());
            var state=new ProjectilePose();state.yaw=angles[0];state.pitch=angles[1];
            pose.pushPose();pose.translate(delta.x,delta.y,delta.z);pose.mulPose(state.rotation(new Quaternionf()));
            TacticalModels.mesh().draw(pose,buffers,LevelRenderer.getLightColor(mc.level,BlockPos.containing(at)));
            pose.popPose();drawn=true;
        }
        if(drawn)buffers.endBatch(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
    }
}
