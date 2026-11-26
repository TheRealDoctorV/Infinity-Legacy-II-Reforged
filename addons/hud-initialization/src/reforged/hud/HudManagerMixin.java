package reforged.hud;

import com.brandon3055.brandonscore.client.hud.HudManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = HudManager.class, remap = false)
abstract class HudManagerMixin {
    @WrapMethod(method = "onLoadComplete")
    private static void loadHudOnClientThread(FMLLoadCompleteEvent event, Operation<Void> loadHud) {
        event.enqueueWork(() -> { loadHud.call(event); });
    }
}
