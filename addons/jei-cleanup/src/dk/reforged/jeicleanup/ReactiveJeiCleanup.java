package dk.reforged.jeicleanup;

import com.mojang.logging.LogUtils;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/** Client presentation only. Never changes enchantment support or crafting recipes. */
@JeiPlugin
@Mod(value = "reforged_jei_cleanup", dist = Dist.CLIENT)
public final class ReactiveJeiCleanup implements IModPlugin {
    private final BeeMachineRecipePlugin beeMachines = new BeeMachineRecipePlugin();
    private static final ResourceLocation REACTIVE = ResourceLocation.fromNamespaceAndPath("ars_nouveau", "reactive");

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("reforged_jei_cleanup", "main");
    }

    @Override
    public void registerRecipes(mezz.jei.api.registration.IRecipeRegistration registration) {
        BeeInformationPages.register(registration,
                cy.jdkdigital.productivebees.compat.jei.ProductiveBeesJeiPlugin.BEE_INGREDIENT);
    }

    @Override
    public void registerAdvanced(mezz.jei.api.registration.IAdvancedRegistration registration) {
        registration.addRecipeManagerPlugin(beeMachines);
    }

    @Override
    public void onRuntimeUnavailable() {
        beeMachines.clearRuntime();
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        beeMachines.setRuntime(runtime);
        var manager = runtime.getRecipeManager();
        List<IJeiAnvilRecipe> clutter = manager.createRecipeLookup(RecipeTypes.ANVIL).get()
                .filter(ReactiveJeiCleanup::isClutter).toList();
        manager.hideRecipes(RecipeTypes.ANVIL, clutter);
        LogUtils.getLogger().info("[REFORGED JEI] Hidden {} Reactive-only anvil previews for ordinary items; enchantment gameplay unchanged", clutter.size());
        BeeRecipeLinks.audit(runtime);
        beeMachines.audit();
    }

    static boolean isClutter(IJeiAnvilRecipe recipe) {
        return !recipe.getLeftInputs().isEmpty() && !recipe.getRightInputs().isEmpty()
                && recipe.getRightInputs().stream().allMatch(ReactiveJeiCleanup::isOnlyReactiveBook)
                && recipe.getLeftInputs().stream().allMatch(stack -> !stack.isEmpty()
                    && !stack.is(Items.BOOK) && !stack.is(Items.ENCHANTED_BOOK)
                    && !stack.isDamageableItem() && !stack.isEnchantable());
    }

    private static boolean isOnlyReactiveBook(ItemStack stack) {
        if (!stack.is(Items.ENCHANTED_BOOK)) return false;
        ItemEnchantments enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return enchantments != null && enchantments.size() == 1
                && enchantments.keySet().stream().allMatch(holder ->
                    holder.unwrapKey().map(key -> key.location().equals(REACTIVE)).orElse(false));
    }
}
