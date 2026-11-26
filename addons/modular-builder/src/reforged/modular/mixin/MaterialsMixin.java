package reforged.modular.mixin;
import java.util.*;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import reforged.modular.MachineController;

@Mixin(value=MultiblockStructure.class,remap=false)
abstract class MaterialsMixin {
    @Inject(method="getNeededItems",at=@At("RETURN"),cancellable=true)
    private void modular$showController(CallbackInfoReturnable<List<ItemStack>> result){
        var expected=MachineController.forShape((MultiblockStructure)(Object)this);
        if(expected==null)return;
        var items=new ArrayList<>(result.getReturnValue());
        items.replaceAll(s -> s.is(expected.getItem()) ? expected.copyWithCount(s.getCount()) : s);
        result.setReturnValue(items);
    }
}
