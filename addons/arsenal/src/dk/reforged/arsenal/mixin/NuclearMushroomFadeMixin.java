package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearSmokeFade;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.nuclear.ClientNuclear;
import ua.zentix.incoming.nuclear.model.MushroomModel;

@Mixin(targets="ua.zentix.incoming.client.nuclear.MushroomField",remap=false)
public abstract class NuclearMushroomFadeMixin {
    @Inject(method="write",at=@At("RETURN"))
    private static void reforged$fade(ClientNuclear.Active a,MushroomModel.Shape s,Vec3 eye,float partial,
        boolean day,double top,float[] data,int offset,CallbackInfo ci) {
        float f=(float)NuclearSmokeFade.opacity(a,partial);
        // Incoming 3.13 LUT: cap sigma, stem tau, skirt sigma, water-column sigma.
        // Foot-column density is already faded by PallField; do not multiply it twice.
        data[offset+17]*=f;data[offset+27]*=f;data[offset+35]*=f;data[offset+55]*=f;
    }
}
