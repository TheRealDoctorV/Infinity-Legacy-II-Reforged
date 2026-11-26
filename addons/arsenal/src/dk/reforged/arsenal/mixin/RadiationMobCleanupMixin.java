package dk.reforged.arsenal.mixin;

import java.util.List;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dk.reforged.arsenal.radiation.RadiationCleanupData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import ua.zentix.incoming.nuclear.Detonation;
import ua.zentix.incoming.nuclear.radiation.MobFallout;

@Mixin(value=MobFallout.class,remap=false)
public abstract class RadiationMobCleanupMixin {
    @WrapMethod(method="expose")
    private void reforged$mobSources(ServerLevel level,List<Detonation> sources,Mob mob,long now,Operation<Void> original){
        var data=RadiationCleanupData.get(level);
        original.call(level,sources.stream().filter(d->!data.contains(d,mob.getX(),mob.getZ())).toList(),mob,now);
    }
}
