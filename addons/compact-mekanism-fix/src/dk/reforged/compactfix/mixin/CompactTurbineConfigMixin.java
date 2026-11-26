package dk.reforged.compactfix.mixin;

import com.CompactMekanismMachines.common.registries.CompactBlockTypes;
import com.CompactMekanismMachines.common.tile.TileEntityCompactIndustrialTurbine;
import mekanism.common.block.attribute.AttributeSideConfig;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.generators.common.content.blocktype.Generator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.LinkedHashSet;

@Mixin(value = CompactBlockTypes.class, remap = false)
public abstract class CompactTurbineConfigMixin {
    @Shadow @Final public static Generator<TileEntityCompactIndustrialTurbine> COMPACT_INDUSTRIAL_TURBINE;

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
    private static void reforged$registerSteamInput(CallbackInfo ci) {
        // Register before block entities and their sided capabilities are constructed.
        // The turbine's own constructor already defines the steam-only input tank.
        var supported = new LinkedHashSet<>(COMPACT_INDUSTRIAL_TURBINE
                .get(AttributeSideConfig.class).supportedTypes());
        supported.add(TransmissionType.CHEMICAL);
        COMPACT_INDUSTRIAL_TURBINE.add(new AttributeSideConfig(supported));
    }
}
