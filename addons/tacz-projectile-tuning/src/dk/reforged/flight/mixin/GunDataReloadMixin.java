package dk.reforged.flight.mixin;

import java.util.HashMap;
import java.util.Map;
import com.google.gson.JsonElement;
import dk.reforged.flight.FlightTuning;
import com.tacz.guns.resource.manager.CommonDataManager;
import com.tacz.guns.resource.manager.GunDataManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = CommonDataManager.class, remap = false)
abstract class GunDataReloadMixin {
    // TaCZ builds both its gameplay registry and its client sync packet from this map.
    @ModifyVariable(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Map<ResourceLocation, JsonElement> tuneFlight(Map<ResourceLocation, JsonElement> original) {
        if (!((Object) this instanceof GunDataManager)) return original;
        var adjusted = new HashMap<>(original);
        adjusted.replaceAll((id, data) -> FlightTuning.adjust(data));
        return adjusted;
    }
}
