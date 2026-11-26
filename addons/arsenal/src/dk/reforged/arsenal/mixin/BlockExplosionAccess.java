package dk.reforged.arsenal.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.*;
import java.util.function.BiConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value=BlockBehaviour.class,remap=false)
public interface BlockExplosionAccess {
    @Invoker("onExplosionHit") void reforged$explode(BlockState state,Level level,BlockPos pos,Explosion explosion,BiConsumer<ItemStack,BlockPos> drops);
}
