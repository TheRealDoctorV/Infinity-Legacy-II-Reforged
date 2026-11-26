package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.RawSmokeSample;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets="ua.zentix.incoming.client.fx.smoke.SmokePreparation$Snapshot",remap=false)
public abstract class SmokeSnapshotMixin implements RawSmokeSample {}
