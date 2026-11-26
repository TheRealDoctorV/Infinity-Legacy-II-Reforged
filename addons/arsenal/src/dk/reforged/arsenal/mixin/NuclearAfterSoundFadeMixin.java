package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.client.NuclearSmokeFade;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.client.sound.AmbientLoop;

/** Owns only the long firestorm aftermath, never the travelling impact wave or its echoes. */
@Mixin(targets="ua.zentix.incoming.client.nuclear.NukeAfter",remap=false)
public abstract class NuclearAfterSoundFadeMixin {
    @Shadow @Final private ClientNuclear.Active a;
    @Shadow @Final private AmbientLoop[] roar;
    @Shadow private AmbientLoop wind;

    // Scale the current request, not cached measurements, to avoid compounding the fade each tick.
    @ModifyVariable(method="loop",at=@At("HEAD"),argsOnly=true,ordinal=0,require=1)
    private float reforged$afterVolume(float volume) {
        return (float)(volume*NuclearSmokeFade.opacity(a,0));
    }

    @Inject(method="tick",at=@At("HEAD"),cancellable=true,require=1)
    private void reforged$expireAftermath(CallbackInfo ci) {
        if(NuclearSmokeFade.opacity(a,0)>0)return;
        for(int i=0;i<roar.length;i++) {
            reforged$stop(roar[i]);roar[i]=null;
        }
        reforged$stop(wind);wind=null;
        // Stop new synthetic fire/collapse events too. Schedule.tick continues outside this object,
        // including genuinely delayed boom/crack, pressure-front wind and propagation echoes.
        ci.cancel();
    }

    @Unique private static void reforged$stop(AmbientLoop loop) {
        if(loop==null)return;
        loop.end();loop.prime();
        Minecraft.getInstance().getSoundManager().stop(loop);
    }
}
