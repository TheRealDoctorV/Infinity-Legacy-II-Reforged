package reforged.display.mixin;

import com.google.gson.JsonElement;
import com.tacz.guns.client.resource.manager.DisplayManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Map;

@Mixin(value=DisplayManager.class,remap=false)
abstract class ScopeReadoutMixin {
    @Inject(method="apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",at=@At("HEAD"))
    private void adjustReadout(Map<ResourceLocation,JsonElement> entries, ResourceManager resources,
                               ProfilerFiller profiler, CallbackInfo callback) {
        for (var entry:entries.entrySet()) {
            if (!entry.getKey().getNamespace().equals("expanded_arsenal") || !entry.getValue().isJsonObject()) continue;
            var display=entry.getValue().getAsJsonObject();
            if (!display.has("model") || !display.get("model").isJsonPrimitive()
                    || !"expanded_arsenal:attachment/nxs_geo".equals(display.get("model").getAsString())
                    || !display.has("text_show")) continue;
            var labels=display.getAsJsonObject("text_show");
            if (!labels.has("ammo_count_text") || !labels.has("custom_text_ammo")) continue;
            var count=labels.getAsJsonObject("ammo_count_text");
            var label=labels.getAsJsonObject("custom_text_ammo");
            if (!"%ammo_count%".equals(count.get("text").getAsString()) || !"AMMO".equals(label.get("text").getAsString())) continue;
            count.addProperty("scale",0.18f);
            count.addProperty("align","center");
            count.addProperty("shadow",true);
            count.addProperty("text","\u00a7fAMMO \u00a7b%ammo_count%");
            labels.remove("custom_text_ammo");
        }
    }
}


