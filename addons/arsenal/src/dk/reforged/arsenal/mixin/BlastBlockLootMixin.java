package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.BlastLoot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=BlockBehaviour.class,remap=false)
public abstract class BlastBlockLootMixin {
    @Redirect(method="onExplosionHit",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;canDropFromExplosion(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;)Z"))
    private boolean reforged$skipLootTables(BlockState state,BlockGetter level,BlockPos pos,Explosion explosion){
        return !BlastLoot.active()&&state.canDropFromExplosion(level,pos,explosion);
    }
}
