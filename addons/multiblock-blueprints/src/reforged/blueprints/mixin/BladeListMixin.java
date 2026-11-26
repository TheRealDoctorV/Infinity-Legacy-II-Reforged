package reforged.blueprints.mixin;
import igentuman.mbtool.util.MultiblockStructure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.List;
@Mixin(value=MultiblockStructure.class,remap=false)
abstract class BladeListMixin {
    @Inject(method="getNeededItems",at=@At("RETURN"))
    private void reforged$list(CallbackInfoReturnable<List<ItemStack>> ci){
        var shape=(MultiblockStructure)(Object)this;
        if(!"mbtool.structure.mekanism_turbine".equals(shape.getName())&&!"mbtool.structure.reforged_industrial_turbine_mekanism".equals(shape.getName()))return;
        int blades=2*(int)shape.getBlocks().values().stream().filter(s->BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().equals("turbine_rotor")).count();
        ci.getReturnValue().add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanismgenerators:turbine_blade")),blades));
    }
}

