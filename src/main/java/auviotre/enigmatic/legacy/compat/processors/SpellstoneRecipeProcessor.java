package auviotre.enigmatic.legacy.compat.processors;

import auviotre.enigmatic.legacy.contents.crafting.SpellstoneTableRecipe;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import auviotre.enigmatic.legacy.registries.EnigmaticRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

import java.util.ArrayList;
import java.util.List;

public class SpellstoneRecipeProcessor implements IComponentProcessor {
    private RecipeHolder<SpellstoneTableRecipe> recipe;

    public void setup(@NotNull Level level, @NotNull IVariableProvider variables) {
        ResourceLocation location = ResourceLocation.parse(variables.get("recipe", level.registryAccess()).asString());
        Item item = BuiltInRegistries.ITEM.get(location);
        RecipeManager manager = level.getRecipeManager();
        List<RecipeHolder<SpellstoneTableRecipe>> recipes = manager.getAllRecipesFor(EnigmaticRecipes.SPELLSTONE_CRAFTING.get());
        for (RecipeHolder<SpellstoneTableRecipe> recipe : recipes) {
            if (recipe.value().getResultItem(level.registryAccess()).is(item)) {
                this.recipe = recipe;
                break;
            }
        }
    }

    public @Nullable IVariable process(Level level, @NotNull String key) {
        if (this.recipe == null) return null;
        SpellstoneTableRecipe recipe = this.recipe.value();
        RegistryAccess access = level.registryAccess();
        if (key.startsWith("core"))
            return IVariable.from(EnigmaticItems.SPELLCORE.toStack(), access);
        else if (key.startsWith("output"))
            return IVariable.from(recipe.getResultItem(access), access);
        else if (key.startsWith("input")) {
            NonNullList<Ingredient> ingredients = recipe.getIngredients();
            int id = Integer.parseInt(key.substring(5));
            if (id > 0 && id <= ingredients.size()) {
                List<ItemStack> items = List.of(ingredients.get(id - 1).getItems());
                if (items.size() > 1 && recipe.isAllDifferent()) {
                    List<ItemStack> list = new ArrayList<>(items);
                    for (int j = 0; j < items.size(); j++) {
                        list.set(j, items.get((j + id) % items.size()));
                    }
                    return IVariable.from(Ingredient.of(list.stream()), access);
                }
                return IVariable.from(ingredients.get(id - 1), access);
            }
        }
        return null;
    }
}
