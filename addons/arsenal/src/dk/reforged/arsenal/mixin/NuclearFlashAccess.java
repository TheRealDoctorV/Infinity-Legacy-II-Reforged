package dk.reforged.arsenal.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import ua.zentix.incoming.client.nuclear.NukeFlash;
@Mixin(value=NukeFlash.class,remap=false)
public interface NuclearFlashAccess {
    @Invoker("reset") static void reforged$reset(){throw new AssertionError();}
}
