package dk.reforged.additions;

import com.raiiiden.taczadditions.client.VariableZoomState;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.input.GunInputHandler;
import com.tacz.guns.client.input.ZoomKey;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.tacz.guns.util.InputExtraCheck;
import dk.reforged.SwitchSight;
import dk.reforged.SightKeys;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Arrays;

@Mixin(value=GunInputHandler.class, remap=false)
abstract class ModifiedSightKeyMixin {
    @Inject(method="onKeyPress", at=@At("HEAD"), cancellable=true)
    private static void switchSight(InputEvent.Key event, CallbackInfo callback) {
        boolean switchView = SightKeys.SWITCH.matches(event.getKey(), event.getScanCode())
                && SightKeys.modifiersMatch(SightKeys.SWITCH, event.getModifiers());
        boolean stepZoom = ZoomKey.ZOOM_KEY.matches(event.getKey(), event.getScanCode())
                && SightKeys.modifiersMatch(ZoomKey.ZOOM_KEY, event.getModifiers());
        if (event.getAction() == GLFW.GLFW_PRESS && (switchView || stepZoom) && handleSight(switchView)) callback.cancel();
    }

    @Inject(method="onMousePressPre", at=@At("HEAD"), cancellable=true)
    private static void mouseSight(InputEvent.MouseButton.Pre event, CallbackInfo callback) {
        if (event.getAction() == GLFW.GLFW_PRESS && SightKeys.SWITCH.matchesMouse(event.getButton())
                && SightKeys.modifiersMatch(SightKeys.SWITCH, event.getModifiers()) && handleSight(true)) {
            event.setCanceled(true);
            callback.cancel();
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private static boolean handleSight(boolean switchView) {
        if (!TacZAdditionsConfig.COMMON.enableVariableZoom.get() || !InputExtraCheck.isInGame()) return false;
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || player.isSpectator() || !IClientPlayerGunOperator.fromLocalPlayer(player).isAim()) return false;
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof IGun gun)) return false;
        if (!switchView) {
            // TaCZ also binds melee to V in this pack. Dispatch only the scope action during ADS.
            ZoomKey.onZoomPress();
            return true;
        }
        var scope = gun.getAttachmentId(stack, AttachmentType.SCOPE);
        boolean builtIn = DefaultAssets.isEmptyAttachmentId(scope);
        if (builtIn && !TacZAdditionsConfig.COMMON.variableZoomAllowBuiltInScopes.get()) return true;
        var id = builtIn ? gun.getBuiltInAttachmentId(stack, AttachmentType.SCOPE) : scope;
        if (DefaultAssets.isEmptyAttachmentId(id)) return true;
        var optic = gun.getAttachment(mc.level.registryAccess(), stack, AttachmentType.SCOPE);
        int[] nodes = TimelessAPI.getClientAttachmentVariantIndex(optic)
                .filter(ClientAttachmentVariantIndex::isReplaceMode).map(ClientAttachmentVariantIndex::getViews)
                .orElseGet(() -> TimelessAPI.getClientAttachmentIndex(id)
                        .map(ClientAttachmentIndex::getViews).orElse(null));
        if (nodes == null || nodes.length < 2 || nodes.length > 256) return true;
        var views = Arrays.stream(nodes).boxed().toList();
        if (SwitchSight.nextView(views, 0) == 0) return true;
        if (builtIn) {
            VariableZoomState.tick();
            BuiltInSightAccess.setSightIndex(SwitchSight.nextView(views, BuiltInSightAccess.sightIndex()));
        } else {
            PacketDistributor.sendToServer(new SwitchSight(gun.getGunId(stack), id, views));
        }
        return true;
    }
}
