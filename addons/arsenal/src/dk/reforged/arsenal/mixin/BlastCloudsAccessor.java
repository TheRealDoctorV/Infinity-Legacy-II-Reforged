package dk.reforged.arsenal.mixin;
import java.util.ArrayDeque;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import ua.zentix.incoming.client.far.FarBlasts;
@Mixin(value=FarBlasts.class,remap=false)
public interface BlastCloudsAccessor {
    @Accessor("EVENTS") static ArrayDeque<Object> reforged$events(){throw new AssertionError();}
    @Accessor("SOUNDS") static ArrayDeque<Object> reforged$sounds(){throw new AssertionError();}
}
