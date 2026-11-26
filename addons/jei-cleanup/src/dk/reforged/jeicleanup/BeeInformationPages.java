package dk.reforged.jeicleanup;

import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredient;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredientFactory;
import cy.jdkdigital.productivebees.setup.BeeReloadListener;
import com.mojang.logging.LogUtils;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** Information pages skipped by PB 13.14's hardcoded productivebees namespace filter. */
public final class BeeInformationPages {
    private BeeInformationPages() {}

    /** The caller supplies ProductiveBeesJeiPlugin.BEE_INGREDIENT, its native JEI type. */
    public static int register(IRecipeRegistration registration, IIngredientType<BeeIngredient> beeType) {
        int added = 0;
        for (var entry : BeeIngredientFactory.getOrCreateList().entrySet()) {
            String id = entry.getKey();
            if (!id.startsWith("reforged:il2_") || !entry.getValue().isConfigurable()) continue;
            var data = BeeReloadListener.INSTANCE.getData(id);
            String description = data.getString("description");
            if (!description.startsWith("reforged.bee.description.il2_")) {
                LogUtils.getLogger().warn("[IL2 JEI] Missing cultivation bee description for {}", id);
                continue;
            }
            Component page = Component.translatable(description);
            if (!data.getBoolean("selfbreed")) {
                // Same notice as Productive Bees' native Information pages.
                page = Component.translatable("productivebees.ingredient.description.selfbreed", page);
            }
            registration.addIngredientInfo(entry.getValue(), beeType, page);
            added++;
        }
        LogUtils.getLogger().info("[IL2 JEI] Registered {} cultivation bee Information pages", added);
        return added;
    }
}
