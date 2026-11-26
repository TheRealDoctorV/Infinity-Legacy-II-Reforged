package dk.reforged;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.List;

public record SwitchSight(ResourceLocation gunId, ResourceLocation scopeId, List<Integer> views)
        implements CustomPacketPayload {
    public static final Type<SwitchSight> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("reforged_additions","switch_sight"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SwitchSight> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, SwitchSight::gunId, ResourceLocation.STREAM_CODEC, SwitchSight::scopeId,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(256)), SwitchSight::views, SwitchSight::new);
    @Override public Type<SwitchSight> type() { return TYPE; }

    // TaCZ stores a display-array index. Several consecutive entries can point to the same model node.
    public static int nextView(List<Integer> views, int current) {
        if (views.size() < 2) return current;
        int start = Math.floorMod(current, views.size());
        for (int step = 1; step < views.size(); step++) {
            int next = (start + step) % views.size();
            if (!views.get(start).equals(views.get(next))) return next;
        }
        return current;
    }

    public static void handle(SwitchSight message, IPayloadContext context) {
        var player = context.player();
        var stack = player.getMainHandItem();
        if (player.isSpectator() || !(stack.getItem() instanceof IGun gun)
                || !message.gunId.equals(gun.getGunId(stack))
                || !message.scopeId.equals(gun.getAttachmentId(stack, AttachmentType.SCOPE))) return;
        var tag = gun.getAttachmentTag(stack, AttachmentType.SCOPE);
        if (tag == null) return;
        int current = AttachmentItemDataAccessor.getZoomNumberFromTag(tag);
        int next = nextView(message.views, current);
        if (next != current) {
            AttachmentItemDataAccessor.setZoomNumberToTag(tag, next);
            gun.setAttachmentTag(stack, AttachmentType.SCOPE, tag);
        }
    }
}
