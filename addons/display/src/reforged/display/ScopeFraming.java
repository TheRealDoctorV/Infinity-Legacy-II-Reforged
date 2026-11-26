package reforged.display;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.client.Minecraft;

public final class ScopeFraming {
    private ScopeFraming() {}

    public static boolean usesPackFraming() {
        var player = Minecraft.getInstance().player;
        if (player == null) return false;
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof IGun gun)) return false;
        var scope = gun.getAttachmentId(stack, AttachmentType.SCOPE);
        return scope != null && switch (scope.getNamespace()) {
            case "asos", "expanded_arsenal" -> true;
            default -> false;
        };
    }
}
