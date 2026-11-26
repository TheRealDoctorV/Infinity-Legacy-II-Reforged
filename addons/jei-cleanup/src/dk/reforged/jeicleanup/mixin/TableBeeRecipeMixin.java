package dk.reforged.jeicleanup.mixin;

import com.blakebr0.extendedcrafting.api.crafting.ITableRecipe;
import cy.jdkdigital.productivebees.compat.jei.ProductiveBeesJeiPlugin;
import dk.reforged.jeicleanup.BeeRecipeLinks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds search links only; all visible slots and gameplay recipes remain native. */
@Mixin(targets = {
    "com.blakebr0.extendedcrafting.compat.jei.category.table.AdvancedTableCategory",
    "com.blakebr0.extendedcrafting.compat.jei.category.table.EliteTableCategory",
    "com.blakebr0.extendedcrafting.compat.jei.category.table.UltimateTableCategory"
}, remap = false)
public abstract class TableBeeRecipeMixin {
    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lnet/minecraft/world/item/crafting/RecipeHolder;Lmezz/jei/api/recipe/IFocusGroup;)V",
            at = @At("TAIL"), remap = false)
    private void il2$linkBeeRecipe(IRecipeLayoutBuilder builder,
            RecipeHolder<ITableRecipe> holder, IFocusGroup focuses, CallbackInfo ci) {
        if (!BeeRecipeLinks.isCultivationRecipe(holder.id())) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var recipe = holder.value();
        BeeRecipeLinks.addLinks(builder, recipe.getResultItem(level.registryAccess()), recipe.getIngredients(),
                ProductiveBeesJeiPlugin.BEE_INGREDIENT);
    }
}
