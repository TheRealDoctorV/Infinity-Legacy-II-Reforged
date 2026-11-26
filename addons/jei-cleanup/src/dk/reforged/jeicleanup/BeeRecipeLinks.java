package dk.reforged.jeicleanup;

import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredient;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredientFactory;
import cy.jdkdigital.productivebees.compat.jei.ProductiveBeesJeiPlugin;
import com.blakebr0.extendedcrafting.compat.jei.category.table.AdvancedTableCategory;
import com.blakebr0.extendedcrafting.compat.jei.category.table.EliteTableCategory;
import com.blakebr0.extendedcrafting.compat.jei.category.table.UltimateTableCategory;
import com.mojang.logging.LogUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Bridge between Productive Bees' entity ingredient and actual crafted spawn eggs. */
public final class BeeRecipeLinks {
    private static final ResourceLocation CONFIGURABLE_EGG = ResourceLocation.parse("productivebees:spawn_egg_configurable_bee");

    private BeeRecipeLinks() {}

    public static boolean isCultivationRecipe(ResourceLocation id) {
        return id.getNamespace().equals("reforged") && id.getPath().startsWith("cultivation/bees/");
    }

    public static BeeIngredient beeFromEgg(ItemStack stack) {
        if (stack.isEmpty() || !CONFIGURABLE_EGG.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return null;
        var entityData = stack.get(DataComponents.ENTITY_DATA);
        if (entityData == null) return null;
        var tag = entityData.copyTag();
        if (!tag.getString("id").equals("productivebees:configurable_bee")) return null;
        return BeeIngredientFactory.getOrCreateList().get(tag.getString("type"));
    }

    public static void addLinks(IRecipeLayoutBuilder builder, ItemStack output, List<Ingredient> inputs,
            IIngredientType<BeeIngredient> beeType) {
        var result = beeFromEgg(output);
        if (result == null || !result.getBeeType().getNamespace().equals("reforged")
                || !result.getBeeType().getPath().startsWith("il2_")) return;
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
                .addIngredient(beeType, result);
        Set<BeeIngredient> predecessors = new HashSet<>();
        for (var input : inputs) {
            for (var stack : input.getItems()) {
                var predecessor = beeFromEgg(stack);
                if (predecessor != null) predecessors.add(predecessor);
            }
        }
        if (!predecessors.isEmpty()) {
            builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                    .addIngredients(beeType, List.copyOf(predecessors));
        }
    }

    /** Confirms the actual JEI index after recipe registration, including the mixin path. */
    public static void audit(IJeiRuntime runtime) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var manager = runtime.getRecipeManager();
        int checked = 0, indexed = 0;
        for (var category : List.of(AdvancedTableCategory.RECIPE_TYPE, EliteTableCategory.RECIPE_TYPE,
                UltimateTableCategory.RECIPE_TYPE)) {
            var recipes = manager.createRecipeLookup(category).get()
                    .filter(holder -> isCultivationRecipe(holder.id())).toList();
            for (var holder : recipes) {
                var bee = beeFromEgg(holder.value().getResultItem(level.registryAccess()));
                checked++;
                if (bee == null) continue;
                var focus = runtime.getJeiHelpers().getFocusFactory().createFocus(
                        RecipeIngredientRole.OUTPUT, ProductiveBeesJeiPlugin.BEE_INGREDIENT, bee);
                if (manager.createRecipeLookup(category).limitFocus(List.of(focus)).get()
                        .anyMatch(found -> found.id().equals(holder.id()))) indexed++;
                else LogUtils.getLogger().warn("[IL2 JEI] Missing bee-to-table lookup for {}", holder.id());
            }
        }
        LogUtils.getLogger().info("[IL2 JEI] Bee preview recipe links verified in live JEI index: {}/{}", indexed, checked);
    }
}
