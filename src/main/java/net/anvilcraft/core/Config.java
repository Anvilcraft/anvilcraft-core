package net.anvilcraft.core;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder STARTUP_BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue MODPACK_MODE;
    public static final ModConfigSpec.BooleanValue CUSTOM_BACKGROUNDS;  
    public static final ModConfigSpec.BooleanValue ADASTRA_TWEAKS;
    public static final ModConfigSpec.IntValue ADASTRA_INTERSTELLAR_TIER;
    public static final ModConfigSpec.BooleanValue EMBER_POWERED_ENDOFLAME;
    public static final ModConfigSpec.DoubleValue EMBER_FUEL_TICKS;
    public static final ModConfigSpec.BooleanValue DISABLE_ENDOFLAME_FUEL;
    public static final ModConfigSpec.BooleanValue USE_BOTANIA_MANA;
    public static final ModConfigSpec.DoubleValue MANA_RATIO;
    public static final ModConfigSpec.IntValue CREATE_BASIN_TANK_COUNT;
    public static final ModConfigSpec.IntValue CREATE_BASIN_TANK_CAPACITY;

    static final ModConfigSpec STARTUP;   
    static final ModConfigSpec COMMON;

    static {
        MODPACK_MODE = STARTUP_BUILDER
            .comment("Is this the Anvilcraft 5 modpack")
            .define("modpackMode", false);

        CUSTOM_BACKGROUNDS = STARTUP_BUILDER
            .comment("Should the custom splash backgrounds be used?")
            .define("customBackgrounds", false);  

        COMMON_BUILDER.push("adastra");

        ADASTRA_TWEAKS = COMMON_BUILDER
            .comment("Enable AdAstra tweaks")
            .define("adastraTweaks", false);

        ADASTRA_INTERSTELLAR_TIER = COMMON_BUILDER
            .comment("Minimum tier for interstellar travel")
            .defineInRange("adastraInterstellarTier", () -> 0, 0, 5);
        
        COMMON_BUILDER.pop();

        COMMON_BUILDER.push("botania");

        EMBER_POWERED_ENDOFLAME = COMMON_BUILDER
            .comment("Should Embers be able to power an Endoflame")
            .define("emberPoweredEndoflame", true);

        EMBER_FUEL_TICKS = COMMON_BUILDER
            .comment("How much ticks one Ember should be able to burn")
            .defineInRange("emberFuelTicks", () -> 1.0, 0.0, Double.MAX_VALUE);

        DISABLE_ENDOFLAME_FUEL = COMMON_BUILDER
            .comment(
                "Should the Endoflame not be able to consume fuel (only use in combination with emberPoweredEndoflame)"
            )
            .define("disableEndoflameFuel", false);

        USE_BOTANIA_MANA = COMMON_BUILDER
            .comment("Should Irons Spells and Spellbooks use Botania mana")
            .define("useBotaniaMana", false);

        MANA_RATIO = COMMON_BUILDER
            .comment(
                "How much Botania mana should one Irons Spells and Spellbooks mana be equal to"
            )
            .defineInRange("manaRatio", () -> 1000.0, 0, Float.MAX_VALUE);
        
        COMMON_BUILDER.pop();

        COMMON_BUILDER.push("create");

        CREATE_BASIN_TANK_COUNT = COMMON_BUILDER
            .comment("How much tanks should the Create basin have")
            .defineInRange("basinTankCount", () -> 2, 2, 64);

        CREATE_BASIN_TANK_CAPACITY = COMMON_BUILDER
            .comment("How much mB should fit in one tank of the Create basin")
            .defineInRange("basinTankCapacity", () -> 1000, 1000, 64000);

        COMMON_BUILDER.pop();

        STARTUP = STARTUP_BUILDER.build();   
        COMMON = COMMON_BUILDER.build();
    }
}
