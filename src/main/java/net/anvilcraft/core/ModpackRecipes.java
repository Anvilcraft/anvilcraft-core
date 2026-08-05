package net.anvilcraft.core;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.RecipesEvent;
import net.anvilcraft.anvillib.recipe.ShapelessRecipeBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModpackRecipes {

    public static void init() {
        Bus.MAIN.register(RecipesEvent.class, ModpackRecipes::onRecipeReload);
    }

    private static void onRecipeReload(RecipesEvent ev) {
        if (!Config.MODPACK_MODE.get()) return;

        ev.removeRecipesMatching((r) -> r.id().getNamespace().equals("projecte"));

        TagKey<Item> resin = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "resin"));
        ev.registerRecipe(
            new ShapelessRecipeBuilder(AnvilcraftCore.id("resin_fragment"), Items.RESIN_FRAGMENT.get().getDefaultInstance())
            .repeat(9, srb -> srb.ingredient(resin))
            .build()
        );

    }
    
}
