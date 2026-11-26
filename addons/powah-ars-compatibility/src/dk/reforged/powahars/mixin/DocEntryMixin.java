package dk.reforged.powahars.mixin;

import com.hollingsworth.arsnouveau.api.documentation.entry.DocEntry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DocEntry.class, remap = false)
abstract class DocEntryMixin {
    @Inject(method = "withRelation(Lnet/minecraft/resources/ResourceLocation;)Lcom/hollingsworth/arsnouveau/api/documentation/entry/DocEntry;",
            at = @At("HEAD"), cancellable = true)
    private void omitReactiveLink(ResourceLocation target, CallbackInfoReturnable<DocEntry> result) {
        if (target.toString().equals("ars_nouveau:reactive_enchantment")) {
            result.setReturnValue((DocEntry) (Object) this);
        }
    }
}
