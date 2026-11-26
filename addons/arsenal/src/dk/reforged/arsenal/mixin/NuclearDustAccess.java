package dk.reforged.arsenal.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import ua.zentix.incoming.client.nuclear.NukeDust;
@Mixin(value=NukeDust.class,remap=false)
public interface NuclearDustAccess {
    @Invoker("reset") static void reforged$reset(){throw new AssertionError();}
}
