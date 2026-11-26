package dk.reforged.additions;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import com.tacz.guns.client.event.FirstPersonRenderGunEvent;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=FirstPersonRenderGunEvent.class, remap=false)
abstract class BuiltInSightRenderMixin {
    @Redirect(method="applyFirstPersonPositioningTransform", at=@At(value="INVOKE",
        target="Lcom/tacz/guns/api/item/nbt/AttachmentItemDataAccessor;getZoomNumberFromTag(Lnet/minecraft/nbt/CompoundTag;)I"))
    private static int currentSight(CompoundTag tag) {
        return tag == null && BuiltInSightAccess.isBuiltIn() ? BuiltInSightAccess.sightIndex()
                : AttachmentItemDataAccessor.getZoomNumberFromTag(tag);
    }
}
