package net.anvilcraft.core;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.RecipesEvent;

public class ModpackRecipes {

    public static void init() {
        Bus.MAIN.register(RecipesEvent.class, ModpackRecipes::onRecipeReload);
    }

    private static void onRecipeReload(RecipesEvent ev) {
        if (!Config.MODPACK_MODE.get()) return;

        ev.removeRecipesMatching((r) -> r.id().getNamespace().equals("projecte"));
    }
    
}
