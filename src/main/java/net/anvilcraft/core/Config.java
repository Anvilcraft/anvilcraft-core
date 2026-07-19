package net.anvilcraft.core;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

        private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue MODPACK_MODE = BUILDER
                        .comment("Is this the Anvilcraft 5 modpack")
                        .define("modpackMode", false);

        public static final ModConfigSpec.BooleanValue EMBER_POWERED_ENDOFLAME = BUILDER
                        .comment("Should Embers be able to power an Endoflame")
                        .define("emberPoweredEndoflame", true);

        public static final ModConfigSpec.DoubleValue EMBER_FUEL_TICKS = BUILDER
                        .comment("How much ticks one Ember should be able to burn")
                        .defineInRange("emberFuelTicks", () -> 1.0, 0.0, Double.MAX_VALUE);

        public static final ModConfigSpec.BooleanValue DISABLE_ENDOFLAME_FUEL = BUILDER
                        .comment("Should the Endoflame not be able to consume fuel (only use in combination with emberPoweredEndoflame)")
                        .define("disableEndoflameFuel", false);
        
        public static final ModConfigSpec.BooleanValue USE_BOTANIA_MANA = BUILDER
                        .comment("Should Irons Spells and Spellbooks use Botania mana")
                        .define("useBotaniaMana", false);

        public static final ModConfigSpec.DoubleValue MANA_RATIO = BUILDER
                        .comment("How much Botania mana should one Irons Spells and Spellbooks mana be equal to")
                        .defineInRange("manaRatio", () -> 1000.0, 0, Float.MAX_VALUE);

        static final ModConfigSpec SPEC = BUILDER.build();

}
