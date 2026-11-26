package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.BlastLoot;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Containers.class,remap=false)
public abstract class BlastContainerLootMixin {
    @Inject(method="dropItemStack",at=@At("HEAD"),cancellable=true)
    private static void reforged$discardContents(Level level,double x,double y,double z,ItemStack stack,CallbackInfo ci){
        if(BlastLoot.active())ci.cancel();
    }
}
