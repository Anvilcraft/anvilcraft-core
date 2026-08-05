package net.anvilcraft.core;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.RecipesEvent;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class Recipes {
    
    public static void init() {
        Bus.MAIN.register(RecipesEvent.class, Recipes::onRecipeReload);
    }

    private static void onRecipeReload(RecipesEvent ev) {
        
        TagKey<Item> netherStarFragment = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("anvilcraft", "fragments/nether_star"));
        ev.registerRecipe(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("anvilcraft", "star_from_fragments"), new ShapelessRecipe(
            "", 
            CraftingBookCategory.MISC, 
            Items.NETHER_STAR.getDefaultInstance(), 
            NonNullList.withSize(9, Ingredient.of(netherStarFragment))
        )));

        ev.registerRecipe(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("anvilcraft", "fragments_from_star"), new ShapelessRecipe(
            "", 
            CraftingBookCategory.MISC, 
            new ItemStack(net.anvilcraft.core.Items.NETHER_STAR_FRAGMENT.get(), 9), 
            NonNullList.withSize(1, Ingredient.of(Items.NETHER_STAR))
        )));

    }

}
