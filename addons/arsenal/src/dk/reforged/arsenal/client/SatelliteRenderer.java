package dk.reforged.arsenal.client;

import dk.reforged.arsenal.SatelliteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import ua.zentix.incoming.client.render.WeaponModels;

public final class SatelliteRenderer extends EntityRenderer<SatelliteEntity> {
    private final WeaponModels.Buffers parts=new WeaponModels.Buffers();
    public SatelliteRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public ResourceLocation getTextureLocation(SatelliteEntity e){return InventoryMenu.BLOCK_ATLAS;}
    @Override public void render(SatelliteEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        try{
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));parts.into(buffers,light);
            boolean coarse=entityRenderDispatcher.distanceToSqr(e)>128*128;
            parts.part(WeaponModels.Mesh.valueOf("REFORGED_SATELLITE"),pose,coarse);
            for(int side:new int[]{-1,1}){
                // Shared pivot with the fixed shaft axle in the authored model.
                // Both ends of the axle stay in place throughout the release.
                pose.pushPose();pose.translate(side*1.76,-3.2,0);
                pose.mulPose(Axis.ZP.rotationDegrees(side*65*e.clawOpening(partial)));
                pose.translate(-side*1.76,3.2,0);
                parts.part(WeaponModels.Mesh.valueOf(side<0?"REFORGED_SATELLITE_CLAW_LEFT":"REFORGED_SATELLITE_CLAW_RIGHT"),pose,coarse);pose.popPose();
            }
            if(!e.released()){
                pose.translate(0,-SatelliteEntity.ROD_OFFSET,0);pose.mulPose(Axis.XP.rotationDegrees(90));
                parts.part(WeaponModels.Mesh.valueOf("REFORGED_ODIN"),pose,coarse);
            }
        }finally{pose.popPose();}
        super.render(e,yaw,partial,pose,buffers,light);
    }
}
