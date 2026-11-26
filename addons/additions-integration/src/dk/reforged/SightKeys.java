package dk.reforged;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.*;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "reforged_additions", value = Dist.CLIENT)
public final class SightKeys {
    public static final KeyMapping SWITCH = new KeyMapping("key.reforged_additions.switch_sight",
            KeyConflictContext.IN_GAME, KeyModifier.SHIFT, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.category.tacz");
    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) { event.register(SWITCH); }

    public static boolean modifiersMatch(KeyMapping key, int flags) {
        int expected = switch (key.getKeyModifier()) {
            case SHIFT -> GLFW.GLFW_MOD_SHIFT;
            case ALT -> GLFW.GLFW_MOD_ALT;
            case CONTROL -> GLFW.GLFW_MOD_CONTROL;
            default -> 0;
        };
        return (flags & (GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_ALT | GLFW.GLFW_MOD_SUPER)) == expected;
    }
}
