package dk.ilii.mining.mixin;

import dk.ilii.mining.OreRules;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.thevortex.allthemodium.events.BlockBreak", remap = false)
public abstract class OreBreakEventMixin {
    @Inject(method = "on", at = @At("HEAD"), cancellable = true, require = 1)
    private static void ilii$allowAutomatedOreMining(BlockEvent.BreakEvent event, CallbackInfo callback) {
        // Skip only ATM's anti-automation handler for its five ore blocks.
        // Never un-cancel the event: claim protection and other handlers still run.
        // This also avoids ATM's original allthemodium-ore deletion on fake-player breaks.
        if (event.getPlayer() instanceof FakePlayer && OreRules.contains(event.getState())) callback.cancel();
    }
}
