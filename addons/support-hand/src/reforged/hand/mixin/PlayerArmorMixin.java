package reforged.hand.mixin;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import reforged.hand.PlayerSupportPose;

@Mixin(HumanoidArmorLayer.class)
abstract class PlayerArmorMixin {
    @Inject(method="setPartVisibility",at=@At("HEAD"))
    private void sleeve(HumanoidModel<?> model,EquipmentSlot slot,CallbackInfo ci){
        if(PlayerSupportPose.drawing!=null)PlayerSupportPose.drawing.armorArm=slot==EquipmentSlot.CHEST?model.leftArm:null;
    }
}
