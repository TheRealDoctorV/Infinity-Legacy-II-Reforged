package reforged.modular.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import igentuman.mbtool.util.MultiblockBuilder;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import reforged.modular.MachineController;

@Mixin(value=MultiblockBuilder.class, remap=false)
abstract class BuildMixin {
    @WrapMethod(method="buildMultiblock")
    private static MultiblockBuilder.BuildResult modular$build(Level world, Player player, ItemStack tool,
            MultiblockStructure shape, BlockPos origin, int rotation, Operation<MultiblockBuilder.BuildResult> build) {
        var previous=MachineController.BUILD.get();
        var controller=MachineController.forShape(shape);
        if (controller==null && previous==null) return build.call(world,player,tool,shape,origin,rotation);
        MachineController.BUILD.set(controller);
        try { return build.call(world,player,tool,shape,origin,rotation); }
        finally {
            if(previous==null) MachineController.BUILD.remove();
            else MachineController.BUILD.set(previous);
        }
    }

    @Redirect(method="buildMultiblock", at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/items/IItemHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"), require=2)
    private static ItemStack modular$matchingController(IItemHandler inventory,int slot) {
        var stack=inventory.getStackInSlot(slot);
        var expected=MachineController.BUILD.get();
        if(expected!=null && stack.is(expected.getItem()) && !ItemStack.isSameItemSameComponents(stack,expected)) return ItemStack.EMPTY;
        return stack;
    }
    @ModifyArg(method="placeBlockAsPlayer",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/Block;setPlacedBy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V"),index=4)
    private static ItemStack modular$controllerAtPlacement(ItemStack stack){return MachineController.typedStack(stack);}
}
