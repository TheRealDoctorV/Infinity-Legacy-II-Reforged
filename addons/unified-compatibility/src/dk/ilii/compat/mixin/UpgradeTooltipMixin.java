package dk.ilii.compat.mixin;

import appeng.api.upgrades.Upgrades;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** All AE2 and addon cards using the shared upgrade registry get the same behavior. */
@Mixin(value=Upgrades.class, remap=false)
public abstract class UpgradeTooltipMixin {
    @Inject(method="getTooltipLinesForCard(Lnet/minecraft/world/level/ItemLike;)Ljava/util/List;",
            at=@At("RETURN"), cancellable=true, require=1)
    private static void ilii$foldCompatibility(ItemLike card, CallbackInfoReturnable<List<Component>> result) {
        if (!Screen.hasShiftDown() && !result.getReturnValue().isEmpty()) {
            // Return a new list; never modify AE2's shared cached tooltip entries.
            result.setReturnValue(List.of(Component.translatable("tooltip.ilii_compat.hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)));
        }
    }
}
