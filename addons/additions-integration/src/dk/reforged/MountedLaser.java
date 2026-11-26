package dk.reforged;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.Set;

public final class MountedLaser {
    // These pack models declare a laser or contain a modeled beam outside the laser slot.
    private static final Set<ResourceLocation> EMITTERS = Set.of(
            ResourceLocation.parse("asos:laser_eotech_ogl_sight"),
            ResourceLocation.parse("asos:sight_eotech_hhs5_ogl_ftc"),
            ResourceLocation.parse("asos:sight_eotech_hhs5_ogl_ftc_nozoom"),
            ResourceLocation.parse("ccrp:sight_gbrs_ogl_viper"),
            ResourceLocation.parse("classicr:sight_canted_laser"),
            ResourceLocation.parse("atea:grip_lb1"),
            ResourceLocation.parse("tacz:grip_vertical_ranger"));
    private static final AttachmentType[] SLOTS = {AttachmentType.SCOPE, AttachmentType.GRIP};

    public static boolean emitter(ItemStack attachment) {
        return attachment != null && attachment.getItem() instanceof IAttachment part
                && EMITTERS.contains(part.getAttachmentId(attachment));
    }

    public static ItemStack find(HolderLookup.Provider registry, ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof IGun gun)) return ItemStack.EMPTY;
        for (var slot : SLOTS) {
            var id = gun.getAttachmentId(stack, slot);
            boolean builtin = DefaultAssets.isEmptyAttachmentId(id);
            if (builtin) id = gun.getBuiltInAttachmentId(stack, slot);
            if (id != null && EMITTERS.contains(id))
                return builtin ? gun.getBuiltinAttachment(stack, slot) : gun.getAttachment(registry, stack, slot);
        }
        return ItemStack.EMPTY;
    }
}
