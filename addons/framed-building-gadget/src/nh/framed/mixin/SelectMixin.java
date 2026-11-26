package nh.framed.mixin;

import nh.framed.*;

import com.direwolf20.buildinggadgets2.common.items.GadgetBuilding;
import com.direwolf20.buildinggadgets2.util.context.ItemActionContext;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;

@Mixin(GadgetBuilding.class)
abstract class SelectMixin {
    @Inject(method="onShiftAction", at=@At("RETURN"))
    private void sampleAfterSelection(ItemActionContext ctx, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> result) {
        if (!ctx.level().isClientSide() && result.getReturnValue().getResult().consumesAction()) {
            var entity = ctx.level().getBlockEntity(ctx.pos());
            FramedBuilding.select(ctx.stack(), entity instanceof FramedBlockEntity frame ? frame : null);
        }
    }
}
