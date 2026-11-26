package dk.reforged.arsenal.mixin;
import java.util.*;
import java.util.function.*;
import dk.reforged.arsenal.client.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.fx.smoke.*;

@Mixin(value=SmokePreparation.class,remap=false)
public abstract class SmokePreparationMixin {
    @Redirect(method="draw(Ljava/util/List;Ljava/util/Set;DDDDLjava/util/function/Predicate;Lua/zentix/incoming/client/fx/smoke/SmokePreparation$Draw;Ljava/util/function/LongSupplier;)V",
        at=@At(value="INVOKE",target="Lua/zentix/incoming/client/fx/smoke/SmokePreparation$Draw;sink(Lua/zentix/incoming/client/fx/smoke/SmokeGrid$Source;D)Lua/zentix/incoming/client/fx/smoke/SmokeGrid$Sink;",ordinal=1))
    private SmokeGrid.Sink reforged$fadeCached(SmokePreparation.Draw draw,SmokeGrid.Source source,double sampledAt,
        List<SmokeGrid.Source> sources,Set<SmokeGrid.Source> inGrid,double seconds,double x,double y,double z,
        Predicate<SmokeBounds> visible,SmokePreparation.Draw original,LongSupplier timer){
        SmokeGrid.Sink sink=draw.sink(source,sampledAt);
        if(source instanceof LaunchSmoke launch)return SmokeControl.fading(sink,launch.reforged$launchOpacity(seconds));
        return source instanceof BlastCloud ? SmokeControl.fading(sink,SmokeControl.opacity(source.age(seconds)*20)) : sink;
    }
}
