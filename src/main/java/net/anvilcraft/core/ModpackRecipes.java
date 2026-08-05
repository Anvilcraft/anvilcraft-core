package net.anvilcraft.core;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.RecipesEvent;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class ModpackRecipes {

    public static void init() {
        Bus.MAIN.register(RecipesEvent.class, ModpackRecipes::onRecipeReload);
    }

    private static void onRecipeReload(RecipesEvent ev) {
        if (!Config.MODPACK_MODE.get()) return;

        ev.removeRecipesMatching((r) -> r.id().getNamespace().equals("projecte"));

        TagKey<Item> resin = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "resin"));
        ev.registerRecipe(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("anvilcraft", "resin_fragment"), new ShapelessRecipe(
            "", 
            CraftingBookCategory.MISC, 
            Items.RESIN_FRAGMENT.get().getDefaultInstance(), 
            NonNullList.withSize(9, Ingredient.of(resin))
        )));

    }
    
}
