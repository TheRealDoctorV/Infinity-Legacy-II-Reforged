package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import java.util.function.BiConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=BlockBehaviour.BlockStateBase.class,remap=false)
public abstract class BlastLootScopeMixin {
    @Redirect(method="onExplosionHit",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/Block;onExplosionHit(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;Ljava/util/function/BiConsumer;)V"))
    private void reforged$withoutLoot(Block block,BlockState state,Level level,BlockPos pos,Explosion explosion,BiConsumer<ItemStack,BlockPos> drops){
        if(!(explosion.getDirectSourceEntity() instanceof MissileEntity)){
            ((BlockExplosionAccess)block).reforged$explode(state,level,pos,explosion,drops);return;
        }
        boolean before=BlastLoot.enter();
        try{((BlockExplosionAccess)block).reforged$explode(state,level,pos,explosion,BlastLoot.DISCARD);}
        finally{BlastLoot.leave(before);}
    }
}
