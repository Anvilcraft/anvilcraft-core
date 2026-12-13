package net.anvilcraft.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;

import net.anvilcraft.anvillib.recipe.IRecipeMapper;
import net.anvilcraft.anvillib.serialization.ReflectedJavaOps;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class UniversalTagMapper implements IRecipeMapper {

    private List<Predicate<RecipeHolder<?>>> mappable = new ArrayList<>();
    private Map<String, String> replacements = new HashMap<>();

    public UniversalTagMapper addReplacement(String input, String replacementTag) {
        replacements.put(input, replacementTag);
        return this;
    }

    public UniversalTagMapper addPredicate(Predicate<RecipeHolder<?>> shoudlMap) {
        mappable.add(shoudlMap);
        return this;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Override
    public RecipeHolder<?> apply(RecipeHolder<?> t) {
        boolean wasModified = false;
        try {
            RecipeSerializer serializer = t.value().getSerializer();
            Object object = serializer.codec().codec().encodeStart(ReflectedJavaOps.INSTANCE, t.value()).getOrThrow();
            wasModified = visit(object);
            if (wasModified) {
                Recipe<?> recipe = (Recipe<?>) serializer.codec().codec().parse(ReflectedJavaOps.INSTANCE, object).getOrThrow();
                return new RecipeHolder<>(t.id(), recipe);
            }
        } catch (Exception e) {
            AnvilcraftCore.LOGGER.error("ALEC: " + t.id(), e);
        }
        return t;
    }

    @Override
    public boolean shouldMap(RecipeHolder<?> recipe) {
        return mappable.stream().anyMatch(p -> p.test(recipe));
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private boolean visit(Object obj) {
        boolean wasModified = false;
        if (obj instanceof Map map) {
            Runnable modify = () -> {};
            for (Entry e : (Set<Entry>) map.entrySet()) {
                if ((e.getKey().equals("item") || e.getKey().equals("fluid") || e.getKey().equals("tag")) && e.getValue() instanceof String id) {
                    if (replacements.containsKey(id)) {
                        String repl = replacements.get(id);
                        modify = () -> {
                            map.put("tag", repl);
                            map.remove("item");
                            map.remove("fluid");
                        };
                        wasModified = true;
                    }
                } else if (e.getKey() instanceof String key && key.contains("output")) {
                    continue;
                } else {
                    wasModified |= this.visit(e.getValue());
                }
            }
            modify.run();
        } else if (obj instanceof Collection col) {
            for (Object element : col) {
                wasModified |= this.visit(element);
            }
        }
        return wasModified;
    }

}
