package dk.reforged.jeicleanup;

import com.mojang.logging.LogUtils;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredient;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredientFactory;
import cy.jdkdigital.productivebees.util.BeeCreator;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;

/** Maps entity previews to actual egg recipes in native machine categories. */
public final class BeeMachineRecipePlugin implements IRecipeManagerPlugin {
    private IRecipeManager manager;
    private IFocusFactory focusFactory;
    private boolean resolving;

    public void setRuntime(IJeiRuntime runtime) {
        attach(runtime.getRecipeManager(), runtime.getJeiHelpers().getFocusFactory());
    }

    /** Dependency boundary also used by the native integration harness. */
    public void attach(IRecipeManager manager, IFocusFactory focusFactory) {
        this.manager = manager;
        this.focusFactory = focusFactory;
    }

    public void clearRuntime() {
        manager = null;
        focusFactory = null;
        resolving = false;
    }

    private static boolean isCustom(BeeIngredient bee) {
        return bee != null && bee.isConfigurable()
                && bee.getBeeType().getNamespace().equals("reforged")
                && bee.getBeeType().getPath().startsWith("il2_");
    }

    private IFocus<ItemStack> eggFocus(IFocus<?> focus) {
        if (manager == null || focusFactory == null || resolving) return null;
        if (!(focus.getTypedValue().getIngredient() instanceof BeeIngredient bee)
                || !bee.isConfigurable()) return null;
        // Native predecessors also receive U links to custom upgrades.
        if (focus.getRole() == RecipeIngredientRole.OUTPUT && !isCustom(bee)) return null;
        if (focus.getRole() != RecipeIngredientRole.OUTPUT
                && focus.getRole() != RecipeIngredientRole.INPUT) return null;
        return focusFactory.createFocus(focus.getRole(), VanillaTypes.ITEM_STACK,
                BeeCreator.getSpawnEgg(bee.getBeeType()));
    }

    private <T> boolean producesCustomBee(IRecipeCategory<T> category, T recipe) {
        return manager.getRecipeIngredients(category, recipe, Set.of(RecipeIngredientRole.OUTPUT))
                .getIngredients(RecipeIngredientRole.OUTPUT).stream()
                .flatMap(value -> value.getItemStack().stream())
                .map(BeeRecipeLinks::beeFromEgg).anyMatch(BeeMachineRecipePlugin::isCustom);
    }

    @Override
    public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
        var mapped = eggFocus(focus);
        if (mapped == null) return List.of();
        resolving = true;
        try {
            var categories = manager.createRecipeCategoryLookup().limitFocus(List.of(mapped)).get().toList();
            var types = new LinkedHashSet<RecipeType<?>>();
            for (var category : categories) {
                if (!matching(category, mapped).isEmpty()) types.add(category.getRecipeType());
            }
            return List.copyOf(types);
        } finally {
            resolving = false;
        }
    }

    private <T> List<T> matching(IRecipeCategory<T> category, IFocus<ItemStack> focus) {
        return manager.createRecipeLookup(category.getRecipeType()).limitFocus(List.of(focus)).get()
                .filter(recipe -> producesCustomBee(category, recipe)).distinct().toList();
    }

    @Override
    public <T, V> List<T> getRecipes(IRecipeCategory<T> category, IFocus<V> focus) {
        var mapped = eggFocus(focus);
        if (mapped == null) return List.of();
        resolving = true;
        try {
            return matching(category, mapped);
        } finally {
            resolving = false;
        }
    }

    @Override
    public <T> List<T> getRecipes(IRecipeCategory<T> category) {
        // No additional recipes: only focused lookups of existing recipes are bridged.
        return List.of();
    }

    public void audit() {
        if (manager == null) return;
        var type = cy.jdkdigital.productivebees.compat.jei.ProductiveBeesJeiPlugin.BEE_INGREDIENT;
        int checked = 0, found = 0;
        Set<RecipeType<?>> machines = new LinkedHashSet<>();
        for (var bee : BeeIngredientFactory.getOrCreateList().values()) {
            if (!isCustom(bee)) continue;
            checked++;
            var focus = focusFactory.createFocus(RecipeIngredientRole.OUTPUT, type, bee);
            var types = getRecipeTypes(focus);
            if (!types.isEmpty()) found++;
            else LogUtils.getLogger().warn("[IL2 JEI] Missing machine acquisition lookup for {}", bee.getBeeType());
            machines.addAll(types);
        }
        LogUtils.getLogger().info("[IL2 JEI] Generic bee machine acquisition links: {}/{} across {} categories",
                found, checked, machines.size());
    }
}
