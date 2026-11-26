package dk.reforged.powahars.mixin;

import com.hollingsworth.arsnouveau.api.documentation.builder.DocEntryBuilder;
import com.hollingsworth.arsnouveau.api.documentation.entry.DocEntry;
import com.hollingsworth.arsnouveau.setup.registry.Documentation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Documentation.class, remap = false)
abstract class DocumentationMixin {
    @Inject(method = "addPage", at = @At("HEAD"), cancellable = true)
    private static void omitReactivePage(DocEntryBuilder builder, CallbackInfoReturnable<DocEntry> result) {
        if (builder.entryId.toString().equals("ars_nouveau:reactive_enchantment")) {
            // Ars connects pages after registration and still expects an entry object here.
            result.setReturnValue(builder.build());
        }
    }
}
