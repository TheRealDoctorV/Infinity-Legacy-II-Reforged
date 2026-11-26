package reforged.display.mixin;

import org.spongepowered.asm.mixin.Mixin;
import reforged.display.HeatCapture;

@Mixin(targets="com.tacz.guns.client.renderer.scope.ScopeThermalRenderer$ThermalBuffers",remap=false)
abstract class HeatCaptureMixin implements HeatCapture {}
