package reforged.modular.mixin;
import igentuman.mbtool.integration.ae2.AE2Helper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import reforged.modular.MachineController;

@Mixin(value=AE2Helper.class,remap=false)
abstract class StorageMixin {
    @ModifyArg(method={"getAvailableAmount","hasEnough","extractItems","isCraftable","startCraftingCalculation"},
        at=@At(value="INVOKE",target="Lappeng/api/stacks/AEItemKey;of(Lnet/minecraft/world/item/ItemStack;)Lappeng/api/stacks/AEItemKey;"),index=0,require=5)
    private static ItemStack modular$controllerKey(ItemStack stack){return MachineController.typedStack(stack);}
}
