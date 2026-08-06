package net.anvilcraft.core;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.RecipesEvent;
import net.anvilcraft.anvillib.recipe.ShapelessRecipeBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class Recipes {
    public static void init() { Bus.MAIN.register(RecipesEvent.class, Recipes::onRecipeReload); }

    private static void onRecipeReload(RecipesEvent ev) {
        TagKey<Item> netherStarFragment = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("anvilcraft", "fragments/nether_star")
        );
        ev.registerRecipe(new ShapelessRecipeBuilder(
                              AnvilcraftCore.id("star_from_fragments"),
                              Items.NETHER_STAR.getDefaultInstance()
        )
                              .repeat(9, srb -> srb.ingredient(netherStarFragment))
                              .build());

        ev.registerRecipe(new ShapelessRecipeBuilder(
                              AnvilcraftCore.id("fragments_from_star"),
                              new ItemStack(net.anvilcraft.core.Items.NETHER_STAR_FRAGMENT.get(), 9)
        )
                              .ingredient(Items.NETHER_STAR)
                              .build());
    }
}
