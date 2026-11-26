package dk.reforged.salvage;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.math.Fraction;

import java.util.*;

final class MaterialPrices {
    record Model(Item item, ResourceLocation id) {
        static Model of(ItemStack stack) {
            if (stack.getItem() instanceof IGun gun) return new Model(stack.getItem(),gun.getGunId(stack));
            if (stack.getItem() instanceof IAttachment part) return new Model(stack.getItem(),part.getAttachmentId(stack));
            return null;
        }
    }
    record Material(Holder<Item> item, DataComponentPatch components) {
        Material(ItemStack stack) { this(stack.getItemHolder(),stack.getComponentsPatch()); }
        ItemStack stack() { return new ItemStack(item,1,components); }
    }
    private final Map<Model,List<RecipeHolder<GunSmithTableRecipe>>> index = new HashMap<>();

    MaterialPrices(Level level) {
        for (var holder : level.getRecipeManager().getAllRecipesFor(ModRecipe.GUN_SMITH_TABLE_CRAFTING.get())) {
            var recipe=holder.value();
            if (holder.id().getNamespace().equals("zugzwang") || trade(recipe)) continue;
            recipe.init(level.registryAccess());
            var model=Model.of(recipe.getOutput());
            if (model!=null) index.computeIfAbsent(model, k -> new ArrayList<>()).add(holder);
        }
        for (var recipes : index.values()) recipes.sort(Comparator.comparing(RecipeHolder::id));
    }

    // Gun packs also publish merchant offers through the gunsmith serializer.
    private static boolean trade(GunSmithTableRecipe recipe) {
        return !recipe.getInputs().isEmpty() && recipe.getInputs().stream().allMatch(line -> {
            var options=line.getIngredient().getItems();
            return options.length>0 && Arrays.stream(options).allMatch(s -> s.is(Items.EMERALD) || s.is(Items.EMERALD_BLOCK));
        });
    }

    Map<Material,Fraction> price(Model model) {
        boolean gun = model.item() instanceof IGun;
        boolean registered = gun ? TimelessAPI.getCommonGunIndex(model.id()).isPresent()
                : TimelessAPI.getCommonAttachmentIndex(model.id()).isPresent();
        if (!registered) return Map.of();
        var price = resolve(model, new HashSet<>());
        if (!price.isEmpty()) return price;

        // The raised versions of these TaCZ optics only have material recipes for the low mount.
        if (!gun && model.id().getNamespace().equals("tacz")) {
            String path = model.id().getPath();
            if (Set.of("sight_acro_rifle", "sight_fastfire_rifle", "sight_deltapoint_rifle", "sight_pk06_rifle").contains(path)) {
                var lowMount = model.id().withPath(path.replace("_rifle", "_pistol"));
                var basePrice = resolve(new Model(model.item(), lowMount), new HashSet<>());
                if (!basePrice.isEmpty()) return basePrice;
            }
        }

        // Loot-only gear has no bill of materials. Value just its metal body, never a trader's currency.
        return Map.of(new Material(new ItemStack(Items.IRON_INGOT)), Fraction.getFraction(gun ? 5 : 3, 1));
    }

    private Map<Material,Fraction> resolve(Model model, Set<Model> path) {
        if (!path.add(model)) return Map.of();
        Map<Material,Fraction> best=Map.of();
        Fraction lowest=null;
        try {
            for (var holder : index.getOrDefault(model,List.of())) {
                var costs=ingredients(holder.value(),path);
                if (costs.isEmpty()) continue;
                var total=costs.values().stream().reduce(Fraction.ZERO,Fraction::add);
                if (lowest==null || total.compareTo(lowest)<0) { best=costs; lowest=total; }
            }
            return best;
        } finally { path.remove(model); }
    }

    private Map<Material,Fraction> ingredients(GunSmithTableRecipe recipe, Set<Model> path) {
        Map<Material,Fraction> costs=new LinkedHashMap<>();
        for (var line : recipe.getInputs()) {
            var ingredient=line.getIngredient();
            var sample=Arrays.stream(ingredient.getItems()).filter(stack -> !stack.isEmpty() && ingredient.test(stack))
                    .min(Comparator.comparingInt(MaterialPrices::preference)
                            .thenComparing(s -> BuiltInRegistries.ITEM.getKey(s.getItem()))).orElse(ItemStack.EMPTY);
            if (sample.isEmpty() || line.getCount()<=0) return Map.of();
            var units=Fraction.getFraction(line.getCount(),recipe.getOutput().getCount());
            var component=Model.of(sample);
            if (component==null) costs.merge(new Material(sample),units,Fraction::add);
            else {
                var source=resolve(component,path);
                if (source.isEmpty()) return Map.of();
                source.forEach((key,amount) -> costs.merge(key,amount.multiplyBy(units),Fraction::add));
            }
        }
        return costs;
    }

    // Tags do not retain the variant used by the crafter. Use one reproducible representative.
    private static int preference(ItemStack s) {
        if (s.is(Items.OAK_LOG) || s.is(Items.OAK_PLANKS) || s.is(Items.GLASS) || s.is(Items.GLASS_PANE)
                || s.is(Items.WHITE_WOOL) || s.is(Items.COBBLESTONE)) return 0;
        return BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("minecraft") ? 1 : 2;
    }
}
