package dk.reforged.workshop.mixin;

import java.util.*;
import com.tacz.guns.client.gui.GunSmithTableScreen;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.resource.pojo.data.block.TabConfig;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;

@Mixin(value = GunSmithTableScreen.class, remap = false)
public interface SmithAccess {
    @Accessor("filterList") com.tacz.guns.client.gui.components.GunPackList workshopFilters();
    @Accessor("recipes") Map<ResourceLocation, List<ResourceLocation>> workshopRecipes();
    @Accessor("recipeKeys") LinkedHashMap<ResourceLocation, TabConfig> workshopTabs();
    @Accessor("selectedRecipe") RecipeHolder<GunSmithTableRecipe> workshopSelected();
    @Accessor("selectedRecipe") void workshopSelect(RecipeHolder<GunSmithTableRecipe> recipe);
    @Accessor("playerIngredientCount") Int2IntArrayMap workshopCounts();
    @Invoker("getPlayerIngredientCount") void workshopCount(RecipeHolder<GunSmithTableRecipe> recipe);
    @Invoker("getSelectedRecipe") RecipeHolder<GunSmithTableRecipe> workshopLookup(ResourceLocation id);
}
