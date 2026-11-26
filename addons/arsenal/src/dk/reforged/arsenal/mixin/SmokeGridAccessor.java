package dk.reforged.arsenal.mixin;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import ua.zentix.incoming.client.fx.smoke.SmokeGrid;
@Mixin(value=SmokeGrid.class,remap=false)
public interface SmokeGridAccessor {
    @Accessor("SOURCES") static List<SmokeGrid.Source> reforged$sources(){throw new AssertionError();}
    @Accessor("IN_GRID") static Set<SmokeGrid.Source> reforged$inGrid(){throw new AssertionError();}
}
