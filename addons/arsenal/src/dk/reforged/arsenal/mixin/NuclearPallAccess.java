package dk.reforged.arsenal.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import ua.zentix.incoming.client.nuclear.NukePall;
@Mixin(value=NukePall.class,remap=false)
public interface NuclearPallAccess {
    @Invoker("reset") static void reforged$reset(){throw new AssertionError();}
}
