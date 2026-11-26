package dk.ilii.compat.mixin;
import dk.ilii.compat.AccelerationCompat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import appeng.core.definitions.ItemDefinition;
import appeng.core.definitions.AEItems;
import net.minecraft.world.item.ItemStack;
@Pseudo
@Mixin(targets="com.beiwu.thaumicenergistics_ce.blockentity.assembler.AssemblerInventoryLayout",remap=false)
public abstract class ArcaneAccelerationSlotsMixin {

 @Redirect(method="canPlaceItem",at=@At(value="INVOKE",target="Lappeng/core/definitions/ItemDefinition;is(Lnet/minecraft/world/item/ItemStack;)Z"))
 private boolean ilii$accept(ItemDefinition<?> definition,ItemStack stack){return definition.is(stack)||(definition==AEItems.SPEED_CARD && AccelerationCompat.isInsane(stack));}

}
