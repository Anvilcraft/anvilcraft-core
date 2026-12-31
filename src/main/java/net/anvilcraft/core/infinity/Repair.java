package net.anvilcraft.core.infinity;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class Repair {
    private static final String NO_OP = "{\"type\":\"minecraft:no_op\",\"config\":{}}";
    private static final String EMPTY_PLACED = "{\"feature\":" + NO_OP + ",\"placement\":[]}";
    private static final String PLAIN_BIOME = "{\"has_precipitation\":false,\"temperature\":0.5,\"downfall\":0.5,\"effects\":{\"fog_color\":12638463,\"water_color\":4159204,\"water_fog_color\":329011,\"sky_color\":7907327},\"spawners\":{},\"spawn_costs\":{},\"carvers\":{},\"features\":[]}";

    public static JsonElement repair(String type, String id, JsonElement json, Function<JsonElement, Boolean> check) {
        boolean error = check.apply(json);
        if (!error) return json;

        if (type.equals("worldgen/biome") && json.isJsonObject()) {
            List<Consumer<JsonObject>> steps = new ArrayList<>();
            steps.add(b -> dropEffect(b, "particle"));
            steps.add(b -> {
                dropEffect(b, "additions_sound");
                dropEffect(b, "mood_sound");
                dropEffect(b, "ambient_sound");
                dropEffect(b, "music");
            });
            steps.add(b -> {
                b.add("spawners", JsonParser.parseString("{}"));
                b.add("spawn_costs", JsonParser.parseString("{}"));
            });
            steps.add(b -> {
                b.add("features", JsonParser.parseString("[]"));
                b.add("carvers", JsonParser.parseString("{}"));
            });
            for (Consumer<JsonObject> step : steps) {
                JsonObject copy = json.getAsJsonObject().deepCopy();
                step.accept(copy);
                if (check.apply(copy) == null) return copy;
            }
            JsonObject copy = json.getAsJsonObject().deepCopy();
            for (Consumer<JsonObject> step : steps) {
                step.accept(copy);
                if (check.apply(copy) == null) return copy;
            }
            return JsonParser.parseString(PLAIN_BIOME);
        }
        if (type.equals("worldgen/configured_feature")) return JsonParser.parseString(NO_OP);
        if (type.equals("worldgen/placed_feature")) return JsonParser.parseString(EMPTY_PLACED);

        return json;
    }

    private static void dropEffect(JsonObject biome, String name) {
        JsonElement effects = biome.get("effects");
        if (effects != null && effects.isJsonObject()) effects.getAsJsonObject().remove(name);
    }
}
