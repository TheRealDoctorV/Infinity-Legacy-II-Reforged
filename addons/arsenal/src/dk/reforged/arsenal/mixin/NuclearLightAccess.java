package dk.reforged.arsenal.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import ua.zentix.incoming.client.nuclear.NukeLight;
@Mixin(value=NukeLight.class,remap=false)
public interface NuclearLightAccess {
    @Invoker("reset") static void reforged$reset(){throw new AssertionError();}
}
