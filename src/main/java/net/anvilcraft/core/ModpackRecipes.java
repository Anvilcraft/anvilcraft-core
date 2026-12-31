package net.anvilcraft.core;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;

import net.anvilcraft.anvillib.Util;
import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.IRecipeMapper;
import net.anvilcraft.anvillib.recipe.InputReplaceRecipeMapper;
import net.anvilcraft.anvillib.recipe.RecipesEvent;
import net.anvilcraft.anvillib.recipe.ShapedRecipeBuilder;
import net.anvilcraft.anvillib.recipe.ShapelessRecipeBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public class ModpackRecipes {
    public static void init() {
        Bus.MAIN.register(RecipesEvent.class, ModpackRecipes::onRecipeReload);
    }

    private static void onRecipeReload(RecipesEvent ev) {
        if (!Config.MODPACK_MODE.get()) return;

        ev.removeRecipesMatching(
            (r) -> r.id().getNamespace().equals("projecte") 
            && !projecteWhitelist(r.id())
        );

        TagKey<Item> resin =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "resin"));
        ev.registerRecipe(new ShapelessRecipeBuilder(
                              AnvilcraftCore.id("resin_fragment"),
                              Items.RESIN_FRAGMENT.get().getDefaultInstance()
        )
                              .repeat(9, srb -> srb.ingredient(resin))
                              .build());

        ev.registerRecipe(new ShapedRecipeBuilder(
                              AnvilcraftCore.id("realms_eye"),
                              Util.stackFromRegistry(
                                  ResourceLocation.fromNamespaceAndPath("endrem", "realms_eye")
                              )
        )
                              .ingredient('e', "minecraft:ender_eye")
                              .ingredient('b', Items.BLAZING_FRAGMENT.get())
                              .ingredient('d', Items.SCULK_FRAGMENT.get())
                              .ingredient('p', Items.PRISMARINE_FRAGMENT.get())
                              .ingredient('s', Items.SUN_FRAGMENT.get())
                              .ingredient('o', Items.OMINOUS_FRAGMENT.get())
                              .ingredient('a', Items.ANCIENT_FRAGMENT.get())
                              .ingredient('r', Items.RESIN_FRAGMENT.get())
                              .ingredient('n', Items.NETHER_STAR_FRAGMENT.get())
                              .pattern("bdp", "oes", "nra")
                              .build());

        ev.registerRecipe(
            new ShapedRecipeBuilder(
                AnvilcraftCore.id("debug_eye"),
                Util.stackFromRegistry(ResourceLocation.fromNamespaceAndPath("endrem", "debug_eye"))
            )
                .ingredient('e', "minecraft:ender_eye")
                .ingredient('s', "places:structure_shard")
                .ingredient('d', "places:debug_item")
                .pattern("sds", "ded", "sds")
                .build()
        );

        ev.registerRecipe(
            new ShapedRecipeBuilder(
                AnvilcraftCore.id("multiverse_eye"),
                Util.stackFromRegistry(
                    ResourceLocation.fromNamespaceAndPath("endrem", "multiverse_eye")
                )
            )
                .ingredient('e', "minecraft:ender_eye")
                .ingredient('f', "beyonddimensions:shattered_space_time_crystallization")
                .pattern("fff", "fef", "fff")
                .build()
        );

        ev.registerRecipe(new ShapedRecipeBuilder(
                              AnvilcraftCore.id("olympian_eye"),
                              Util.stackFromRegistry(
                                  ResourceLocation.fromNamespaceAndPath("endrem", "olympian_eye")
                              )
        )
                              .ingredient('c', "iceandfire:cyclops_eye")
                              .ingredient('t', "iceandfire:siren_tear")
                              .ingredient('h', "iceandfire:hydra_heart")
                              .ingredient('e', "cataclysm:essence_of_the_storm")
                              .ingredient('s', "iceandfire:sea_serpent_scales_blue")
                              .ingredient('l', "cataclysm:lacrima")
                              .pattern("ltl", "ecs", "lhl")
                              .build());

        ev.mapRecipes(new InputReplaceRecipeMapper().replace("chronodawn:eye_of_chronos", "endrem:chronos_eye"));

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("cataclysm", "abyssal_sacrifice"),
            r
            -> new ShapelessRecipeBuilder(
                   AnvilcraftCore.id("abyssal_sacrifice"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .ingredient("#anvilcraft:hearts")
                   .ingredient("cataclysm:ancient_metal_ingot")
                   .ingredient("cataclysm:black_steel_ingot")
                   .ingredient("cataclysm:witherite_ingot")
                   .ingredient("cataclysm:ignitium_ingot")
                   .ingredient("cataclysm:cursium_ingot")
                   .ingredient("undergarden:forgotten_ingot")
                   .ingredient("psi:psimetal")
                   .ingredient("cataclysm:monstrous_horn")
                   .build()
        );

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("cataclysm", "abyssal_sacrifice2"));

        ev.removeRecipesMatching(foreignRecipePredicate("ae2:logic_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("ae2:calculation_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("ae2:engineering_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("extendedterminal:compat_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("extendedae:concurrent_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("appflux:energy_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("appgen:origination_processor"));
        ev.removeRecipesMatching(foreignRecipePredicate("advanced_ae:quantum_processor"));

        ev.removeRecipesMatching(foreignRecipePredicate("electrodynamics:circuitbasic"));
        ev.removeRecipesMatching(foreignRecipePredicate("electrodynamics:circuitadvanced"));
        ev.removeRecipesMatching(foreignRecipePredicate("electrodynamics:circuitelite"));
        ev.removeRecipesMatching(foreignRecipePredicate("electrodynamics:circuitultimate"));

        ev.removeRecipesMatching(
            foreignRecipePredicate("beyonddimensions:unstable_space_time_fragment")
        );
        ev.removeRecipesMatching(foreignRecipePredicate("beyonddimensions:net_creater"));

        ev.removeRecipesMatching(r -> r.id().getPath().startsWith("crafting/alloy/"));
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("oritech", "motor/motorcraft"), 
            new InputReplaceRecipeMapper().replace("#c:ingots/nickel", "#c:ingots/osmium")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("oritech", "crafting/magnet"), 
            new InputReplaceRecipeMapper().replace("#c:ingots/nickel", "#c:ingots/osmium")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("oritech", "crafting/pulverizer"), 
            new InputReplaceRecipeMapper().replace("#c:ingots/nickel", "#c:ingots/osmium")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("oritech", "crafting/pulverizeralt"), 
            new InputReplaceRecipeMapper().replace("#c:ingots/nickel", "#c:ingots/osmium")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("oritech", "crafting/basicgen"), 
            new InputReplaceRecipeMapper().replace("#c:ingots/nickel", "#c:ingots/osmium")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("oritech", "crafting/smallstorage"), 
            new InputReplaceRecipeMapper().replace("#c:ingots/nickel", "#c:ingots/osmium")
        );

        ev.removeRecipesMatching(foreignRecipePredicate("cyberspace:quantum_core"));
        ev.removeRecipesMatching(foreignRecipePredicate("cyberspace:synthetic_capsule"));

        ev.removeRecipesMatching(foreignRecipePredicate("ad_astra:fuel_refinery"));
        ev.removeRecipesMatching(foreignRecipePredicate("ad_astra:etrionic_blast_furnace"));
        ev.removeRecipesMatching(foreignRecipePredicate("ad_astra:coal_generator"));
        ev.removeRecipesMatching(foreignRecipePredicate("ad_astra:compressor"));
        ev.removeRecipesMatching(foreignRecipePredicate("ad_astra:water_pump"));
        ev.removeRecipesMatching(foreignRecipePredicate("ad_astra:energizer"));

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "brass_flywheel"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("brass_flywheel"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('B', "#c:ingots/brass")
                .ingredient('C', "create:brass_casing")
                .pattern("BBB", "BCB", "BBB")
                .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "bronze_flywheel"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("bronze_flywheel"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('B', "#steampowered:bronze")
                .ingredient('C', "create:copper_casing")
                .pattern("BBB", "BCB", "BBB")
                .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "cast_iron_flywheel"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("cast_iron_flywheel"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('B', "#c:ingots/iron")
                .ingredient('C', "create:copper_casing")
                .pattern("BBB", "BCB", "BBB")
                .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "steel_flywheel"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("steel_flywheel"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('B', "#c:ingots/steel")
                .ingredient('C', "tfmg:steel_casing")
                .pattern("BBB", "BCB", "BBB")
                .build()
        );

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "furnace_engine"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("furnace_engine"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('P', "#c:plates/brass")
                .ingredient('B', "#c:ingots/brass")
                .ingredient('I', "minecraft:piston")
                .ingredient('C', "create:brass_casing")
                .pattern("PPB", "PCI", "PPB")
                .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "bronze_steam_engine"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("bronze_steam_engine"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('P', "#steampowered:bronzeplate")
                .ingredient('B', "#steampowered:bronze")
                .ingredient('I', "minecraft:piston")
                .ingredient('C', "create:fluid_pipe")
                .pattern("PCB", "PCI", "PCB")
                .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "cast_iron_steam_engine"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("cast_iron_steam_engine"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('P', "#c:plates/iron")
                .ingredient('B', "#c:ingots/iron")
                .ingredient('I', "minecraft:piston")
                .ingredient('C', "create:fluid_pipe")
                .pattern("PCB", "PCI", "PCB")
                .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("steampowered", "steel_steam_engine"), 
            r -> new ShapedRecipeBuilder(AnvilcraftCore.id("steel_steam_engine"), r.value().getResultItem(RegistryAccess.EMPTY))
                .ingredient('P', "#c:plates/steel")
                .ingredient('B', "#c:ingots/steel")
                .ingredient('I', "minecraft:piston")
                .ingredient('C', "create:fluid_pipe")
                .pattern("PCB", "PCI", "PCB")
                .build()
        );

        ev.removeRecipesMatching(foreignRecipePredicate("undergarden:catalyst"));

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("railcraft", "brass_ingot_crafted_with_ingots"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("railcraft", "bronze_ingot_crafted_with_ingots"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("crossroads", "base_materials/bronze_alloy_ingot"));

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("mekanismgenerators", "generator/wind"));

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("oritech", "foundry/alloy/compat/enderio/soularium"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("oritech", "mixing/compat/create/steel"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("oritech", "compat/enderio/alloy/steel"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("oritech", "foundry/alloy/steel"));

        ev.removeRecipesMatching(r -> {
            if (!r.id().getNamespace().equals("oritech")) return false;
            if (!r.id().getPath().contains("compat/")) return false;
            return r.id().getPath().contains("duratium") || r.id().getPath().contains("duration") || r.id().getPath().contains("enderio_endergy");
        });
        
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("railcraft", "manual_rolling_machine"));

        ev.registerRecipe(new ShapedRecipeBuilder(
            ResourceLocation.fromNamespaceAndPath("anvilcraft", "iron_band"), 
            Util.stackFromRegistry(ResourceLocation.fromNamespaceAndPath("projecte", "iron_band"))
        )
        .pattern(" S ", "S S", " S ")
        .ingredient('S', "#anvilcraft:better_steel")
        .build());

        ev.registerRecipe(new ShapedRecipeBuilder(
            ResourceLocation.fromNamespaceAndPath("anvilcraft", "gravity_ring"), 
            Util.stackFromRegistry(ResourceLocation.fromNamespaceAndPath("projecte", "swiftwolf_rending_gale"))
        )
        .pattern(" G ", "GRG", " G ")
        .ingredient('R', "projecte:iron_band")
        .ingredient('G', "aether:enchanted_gravitite")
        .build());

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("oritech", "augment/flight"));

        ev.removeRecipesMatching(r -> r.id().getNamespace().equals("naturescompass"));
        ev.removeRecipesMatching(r -> r.id().getNamespace().equals("explorerscompass"));

        UniversalTagMapper tagMapper = new UniversalTagMapper();
        tagMapper.addPredicate(r -> r.id().getNamespace().startsWith("modern_industrialization"));
        tagMapper.addPredicate(r -> r.id().getPath().contains("mi_cutting_machine"));
        tagMapper.addPredicate(r -> r.id().getNamespace().equals("tfmg"));
        tagMapper.addReplacement("modern_industrialization:plant_oil", "c:plantoil");
        tagMapper.addReplacement("modern_industrialization:lubricant", "c:lubricant");
        tagMapper.addReplacement("modern_industrialization:naphtha", "c:naphtha");
        tagMapper.addReplacement("modern_industrialization:coke", "c:coal_coke");
        tagMapper.addReplacement("modern_industrialization:oxygen", "c:oxygen");
        tagMapper.addReplacement("modern_industrialization:hydrogen", "c:hydrogen");
        tagMapper.addReplacement("modern_industrialization:sulfuric_acid", "c:sulfuric_acid");
        tagMapper.addReplacement("modern_industrialization:ethylene", "c:ethylene");
        tagMapper.addReplacement("modern_industrialization:hydrochloric_acid", "c:hydrochloric_acid");
        tagMapper.addReplacement("modern_industrialization:ethanol", "c:ethanol");
        tagMapper.addReplacement("modern_industrialization:chlorine", "c:chlorine");
        tagMapper.addReplacement("tfmg:hardened_planks", "immersiveengineering:treated_wood");
        tagMapper.addReplacement("tfmg:heavy_plate", "c:plates/steel");
        tagMapper.addReplacement("tfmg:silicon_ingot", "c:silicon");
        tagMapper.addReplacement("tfmg:ethylene", "c:ethylene");
        tagMapper.addReplacement("tfmg:bauxite_powder", "c:dusts/bauxite");
        tagMapper.addReplacement("modern_industrialization:bauxite_dust", "c:dusts/bauxite");
        ev.mapRecipes(tagMapper);


        IRecipeMapper celestechMapper = new InputReplaceRecipeMapper()
            .replace("#c:ingots/copper", "#c:ingots/osmium")
            .replace("#c:ingots/invar", "#c:ingots/osmium")
            .replace("minecraft:copper_ingot", "#c:ingots/osmium");
        ev.mapRecipes(new IRecipeMapper() {

            @Override
            public RecipeHolder<?> apply(RecipeHolder<?> t) {
                return celestechMapper.apply(t);
            }

            @Override
            public boolean shouldMap(RecipeHolder<?> recipe) {
                return recipe.id().getPath().startsWith("mesa/") && recipe.id().getNamespace().equals("celestech") && celestechMapper.shouldMap(recipe);
            }
            
        });

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("railcraft", "invar_ingot_crafted_with_ingots"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("minecraft", "dragon_breath"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("celestech", "fundicion/lingote_acero"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("celestech", "horno_arco/lingote_acero"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("electrodynamics", "machine_creative_power_source"));

        for (String suffix : new String[]{"1k", "4k", "16k", "64k", "256k", "1m", "4m", "16m", "64m", "256m"}) {
            ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("appgen", "crafting/flux_generator_" + suffix));
        }

        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("adv_rocketry", "legacy/platepress"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("adv_rocketry", "processing/ingotsteel"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("adv_rocketry", "processing/iocircuitboard_prec"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("adv_rocketry", "processing/controlcircuitboard_prec"));

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("adv_rocketry", "legacy/iocircuitboard"),
            new InputReplaceRecipeMapper().replace("#minecraft:wooden_slabs", "#anvilcraft:control_circuit")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("adv_rocketry", "legacy/controlcircuitboard"),
            new InputReplaceRecipeMapper().replace("#minecraft:wooden_slabs", "#anvilcraft:control_circuit")
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("adv_rocketry", "legacy/massdetector"),
            new InputReplaceRecipeMapper().replace("#c:gems/dilithium", "adv_rocketry:titanium_aluminide_ingot")
        );

        UniversalTagMapper darkMatterMapper = new UniversalTagMapper();
        darkMatterMapper.addPredicate(r -> r.id().getNamespace().equals("projecte"));
        darkMatterMapper.addPredicate(r -> r.id().getNamespace().equals("celestech"));
        darkMatterMapper.addReplacement("projecte:dark_matter", "anvilcraft:dark_matter");
        darkMatterMapper.addReplacement("celestech:dark_matter", "anvilcraft:dark_matter");
        ev.mapRecipes(darkMatterMapper);

        ev.removeRecipesMatching(foreignRecipePredicate("assemblylinemachines:steel_ingot"));
        ev.removeRecipesMatching(foreignRecipePredicate("draconicevolution:crafting_core"));

        miningGadgetsRecipes(ev);
        buildingGadgetsRecipes(ev);
        laserioRecipes(ev);
        dysonCubeProjectRecipes(ev);
        rftoolsRecipes(ev);
        tempadRecipes(ev);
        shrinkRecipes(ev);
        superFactoryManagerRecipes(ev);
        hostileNeuralNetworksRecipes(ev);
        mffsRecipes(ev);
        stevesCartsRecipes(ev);
        modernIndustrializationRecipes(ev);
        placesRecipes(ev);
        addQuartzRecipes(ev);
        avaritiaRecipes(ev);
    }

    private static Predicate<RecipeHolder<?>> foreignRecipePredicate(String itemId) {
        ItemStack stack = Util.stackFromRegistry(ResourceLocation.parse(itemId));
        return r
            -> !r.id().getNamespace().equals("anvilcraft")
                       && getRecipeOutput(r.value()) instanceof ItemStack s
                   ? ItemStack.isSameItem(stack, s)
                   : false;
    }

    private static ItemStack getRecipeOutput(Recipe<?> recipe) {
        try {
            return recipe.getResultItem(RegistryAccess.EMPTY);
        } catch (Exception e) { return null; }
    }

    private static void miningGadgetsRecipes(RecipesEvent ev) {
        // Tools
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "mininggadget_simple"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("mininggadget_1"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("dtf", "dpb", "dtf")
                   .ingredient('d', net.minecraft.world.item.Items.DIAMOND)
                   .ingredient('b', "powah:battery_basic")
                   .ingredient('t', "justdirethings:template_ferricore")
                   .ingredient('f', "justdirethings:ferricore_ingot")
                   .ingredient('p', "justdirethings:ferricore_pickaxe")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "mininggadget_fancy"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("mininggadget_2"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("dtf", "dpb", "dtf")
                   .ingredient('d', net.minecraft.world.item.Items.DIAMOND)
                   .ingredient('b', "powah:battery_niotic")
                   .ingredient('t', "justdirethings:template_blazegold")
                   .ingredient('f', "justdirethings:blazegold_ingot")
                   .ingredient('p', "justdirethings:blazegold_pickaxe")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "mininggadget"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("mininggadget_3"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("dtf", "dpb", "dtf")
                   .ingredient('d', net.minecraft.world.item.Items.NETHERITE_INGOT)
                   .ingredient('b', "powah:battery_spirited")
                   .ingredient('t', "justdirethings:template_celestigem")
                   .ingredient('f', "justdirethings:celestigem")
                   .ingredient('p', "justdirethings:celestigem_pickaxe")
                   .build()
        );

        // Upgrades
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_size_1"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:diamond_block",
                    Util.ingredientFromString("justdirethings:celestigem_block")
                )
                .replace(
                    "minecraft:diamond_pickaxe",
                    Util.ingredientFromString("justdirethings:celestigem_pickaxe")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_size_2"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:diamond_block",
                    Util.ingredientFromString("justdirethings:celestigem_block")
                )
                .replace(
                    "minecraft:netherite_block",
                    Util.ingredientFromString("justdirethings:eclipsealloy_block")
                )
                .replace(
                    "minecraft:netherite_pickaxe",
                    Util.ingredientFromString("justdirethings:eclipsealloy_pickaxe")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_size_3"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:netherite_block",
                    Util.ingredientFromString("justdirethings:eclipsealloy_block")
                )
                .replace(
                    "minecraft:netherite_pickaxe",
                    Util.ingredientFromString("justdirethings:eclipsealloy_pickaxe")
                )
                .replace(
                    "#c:ender_pearls",
                    Util.ingredientFromString("justdirethings:time_crystal")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_silk"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:golden_apple",
                    Ingredient.of(net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE)
                )
                .replace(
                    "#c:ingots/gold",
                    Util.ingredientFromString("justdirethings:blazegold_ingot")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_light_placer"),
            new InputReplaceRecipeMapper().replace(
                "minecraft:glowstone_dust",
                Util.ingredientFromString("justdirethings:blazegold_ingot")
            )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_fortune_1"),
            new InputReplaceRecipeMapper().replace(
                "minecraft:iron_block",
                Util.ingredientFromString("justdirethings:ferricore_block")
            )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_fortune_2"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:gold_block",
                    Util.ingredientFromString("justdirethings:blazegold_block")
                )
                .replace(
                    "minecraft:lapis_block",
                    Util.ingredientFromString("actuallyadditions:empowered_palis_crystal_block")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_fortune_3"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:diamond",
                    Util.ingredientFromString("justdirethings:celestigem_block")
                )
                .replace(
                    "minecraft:lapis_block",
                    Util.ingredientFromString("actuallyadditions:empowered_palis_crystal_block")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_range_1"),
            new InputReplaceRecipeMapper().replace(
                "minecraft:diamond",
                Util.ingredientFromString("justdirethings:ferricore_ingot")
            )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_range_2"),
            new InputReplaceRecipeMapper().replace(
                "minecraft:emerald",
                Util.ingredientFromString("justdirethings:blazegold_ingot")
            )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_range_3"),
            new InputReplaceRecipeMapper()
                .replace(
                    "minecraft:emerald_block",
                    Util.ingredientFromString("justdirethings:celestigem")
                )
                .replace(
                    "minecraft:diamond_block",
                    Util.ingredientFromString("justdirethings:celestigem")
                )
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_battery_1"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("mininggadgets_upgrade_battery_1"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("xxx", "xtx", "xxx")
                   .ingredient('x', "powah:capacitor_basic")
                   .ingredient('t', "mininggadgets:upgrade_empty")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_battery_2"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("mininggadgets_upgrade_battery_2"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("xxx", "xtx", "xxx")
                   .ingredient('x', "powah:capacitor_hardened")
                   .ingredient('t', "mininggadgets:upgrade_battery_1")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_battery_3"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("mininggadgets_upgrade_battery_3"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("xxx", "xtx", "xxx")
                   .ingredient('x', "powah:capacitor_niotic")
                   .ingredient('t', "mininggadgets:upgrade_battery_2")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mininggadgets", "upgrade_magnet"),
            new InputReplaceRecipeMapper()
                .replace(
                    "#c:ingots/iron",
                    Util.ingredientFromString("justdirethings:ferricore_ingot")
                )
                .replace(
                    "#c:ingots/gold",
                    Util.ingredientFromString("justdirethings:blazegold_ingot")
                )
        );
    }

    private static void buildingGadgetsRecipes(RecipesEvent ev) {
        var mapper = new InputReplaceRecipeMapper()
                         .replace(
                             "#c:ingots/iron",
                             Util.ingredientFromString("justdirethings:ferricore_ingot")
                         )
                         .replace(
                             "#c:gems/diamond",
                             Util.ingredientFromString("justdirethings:blazegold_ingot")
                         )
                         .replace(
                             "#c:gems/emerald",
                             Util.ingredientFromString("justdirethings:celestigem")
                         )
                         .replace(
                             "#c:dusts/redstone",
                             Util.ingredientFromString("actuallyadditions:restonia_crystal")
                         )
                         .replace(
                             "#c:gems/lapis",
                             Util.ingredientFromString("actuallyadditions:palis_crystal")
                         );

        var gadgets = new String[] {
            "gadget_building",  "gadget_exchanging",  "gadget_copy_paste",
            "gadget_cut_paste", "gadget_destruction",
        };
        for (var gadget : gadgets) {
            ev.mapRecipeID(
                ResourceLocation.fromNamespaceAndPath("buildinggadgets2", gadget),
                mapper
            );
        }
    }

    private static void laserioRecipes(RecipesEvent ev) {
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("laserio", "logic_chip_raw"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("laserio_logic_chip_raw"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("crc", "bfb", "crc")
                   .ingredient('c', "justdirethings:polymorphic_catalyst")
                   .ingredient('r', net.minecraft.world.item.Items.REDSTONE_BLOCK)
                   .ingredient('b', "justdirethings:blazegold_ingot")
                   .ingredient('f', "justdirethings:ferricore_block")
                   .build()
        );

        // new recipe added in JSON
        ev.removeRecipesMatching(foreignRecipePredicate("laserio:logic_chip"));
    }

    private static void dysonCubeProjectRecipes(RecipesEvent ev) {
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("dysoncubeproject", "beam"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("dysoncubeproject_beam"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("hdh", "hdh", "hdh")
                   .ingredient('h', "mekanism:hdpe_sheet")
                   .ingredient('d', "#c:ingots/duratium")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("dysoncubeproject", "solar_sail"),
            r -> {
                var res = r.value().getResultItem(RegistryAccess.EMPTY);
                res.setCount(4);
                return new ShapedRecipeBuilder(
                           AnvilcraftCore.id("dysoncubeproject_solar_sail"),
                           res
                )
                    .pattern("sfs", "fSf", "sfs")
                    .ingredient('s', "pneumaticcraft:solar_cell")
                    .ingredient('f', "oritech:fluxite")
                    .ingredient('S', "mekanism:hdpe_stick")
                    .build();
            }
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("dysoncubeproject", "ray_receiver_controller"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("dysoncubeproject_ray_receiver_controller"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("sss", "obo", "ici")
                   .ingredient('s', "dysoncubeproject:solar_sail")
                   .ingredient('o', "#c:ingots/osmium")
                   .ingredient('b', "dysoncubeproject:beam")
                   .ingredient('i', net.minecraft.world.item.Items.IRON_BLOCK)
                   .ingredient('c', "modern_industrialization:turbo_machine_hull")
                   .build()
        );
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("dysoncubeproject", "em_railejector_controller"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("dysoncubeproject_em_railejector_controller"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("drb", "rcb", "sss")
                   .ingredient('s', net.minecraft.world.item.Items.STONE_SLAB)
                   .ingredient('r', "#c:ingots/osmium")
                   .ingredient('b', "dysoncubeproject:beam")
                   .ingredient('d', net.minecraft.world.item.Items.DIAMOND)
                   .ingredient('c', "modern_industrialization:turbo_machine_hull")
                   .build()
        );
    }

    private static void rftoolsRecipes(RecipesEvent ev) {
        ev.mapRecipes(new InputReplaceRecipeMapper()
                          .replace("deepresonance:machine_frame", "rftoolsbase:machine_frame"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("deepresonance", "machine_frame"));

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("rftoolsbase", "machine_frame"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("rftoolsbase_machine_frame"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("sls", "grg", "sls")
                   .ingredient('s', "#c:ingots/steel")
                   .ingredient('l', net.minecraft.world.item.Items.LAPIS_LAZULI)
                   .ingredient('g', net.minecraft.world.item.Items.GOLD_INGOT)
                   .ingredient('r', net.minecraft.world.item.Items.REDSTONE_BLOCK)
                   .build()
        );

        ev.mapRecipeID(
                ResourceLocation.fromNamespaceAndPath("rftoolsutility", "matter_transmitter"),
                new InputReplaceRecipeMapper().replace("#c:ender_pearls", "enderio:ender_crystal")
        );

        ev.mapRecipeID(
                ResourceLocation.fromNamespaceAndPath("rftoolsutility", "matter_receiver"),
                new InputReplaceRecipeMapper().replace("#c:ender_pearls", "enderio:ender_crystal")
        );
    }

    private static void tempadRecipes(RecipesEvent ev) {
        // re-added in JSON
        ev.removeRecipesMatching(foreignRecipePredicate("tempad:time_steel"));

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("tempad", "tempad"),
            new InputReplaceRecipeMapper()
                .replace("minecraft:redstone_lamp", "mekanism:ultimate_control_circuit")
        );

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("tempad", "workstation"),
            new InputReplaceRecipeMapper()
                .replace("#c:gems/quartz", "mekanism:ultimate_control_circuit")
        );
    }

    private static void shrinkRecipes(RecipesEvent ev) {
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("shrink", "shrinking_device"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("shrink_shrinking_device"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("cpc", "csc", "cbc")
                   .ingredient('c', "pneumaticcraft:ingot_iron_compressed")
                   .ingredient('p', "#ae2:illuminated_panel")
                   .ingredient('s', "ae2:singularity")
                   .ingredient('b', "powah:battery_blazing")
                   .build()
        );
    }

    private static void superFactoryManagerRecipes(RecipesEvent ev) {
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("sfm", "cable"),
            new InputReplaceRecipeMapper().replace(
                "minecraft:light_weighted_pressure_plate",
                "integrateddynamics:crystalized_menril_block"
            )
        );

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("sfm", "network_tool"),
            new InputReplaceRecipeMapper()
                .replace("minecraft:iron_ingot", "integrateddynamics:crystalized_menril_chunk")
        );
    }

    private static void hostileNeuralNetworksRecipes(RecipesEvent ev) {
        var mapper = new InputReplaceRecipeMapper()
                         .replace("#c:obsidians", "cyberspace:virtual_machine_core")
                         .replace("minecraft:comparator", "mekanism:ultimate_control_circuit");

        for (var machine : new String[] { "sim_chamber", "loot_fabricator", "data_center" }) {
            ev.mapRecipeID(
                ResourceLocation.fromNamespaceAndPath("hostilenetworks", machine),
                mapper
            );
        }

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("hostilenetworks", "deep_learner"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("hostilenetworks_deep_learner"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("odo", "pDp", "oso")
                   .ingredient('d', "#ae2:illuminated_panel")
                   .ingredient('o', "mekanism:ingot_refined_obsidian")
                   .ingredient('s', "justdirethings:sensort2")
                   .ingredient('p', "ae2:engineering_processor")
                   .ingredient('D', "computercraft:disk_drive")
                   .build()
        );

        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("hostilenetworks", "framework"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("hostilenetworks_blank_data_model"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("ege", "gSg", "ooo")
                   .ingredient('S', "ae2:spatial_cell_component_2")
                   .ingredient('o', "mekanism:ingot_refined_obsidian")
                   .ingredient('e', net.minecraft.world.item.Items.ENDER_EYE)
                   .ingredient('g', net.minecraft.world.item.Items.TINTED_GLASS)
                   .build()
        );
    }

    private static void mffsRecipes(RecipesEvent ev) {
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("mffs", "focus_matrix"),
            new InputReplaceRecipeMapper()
                .replace("#c:gems/diamond", "mekanism:elite_control_circuit")
        );
    }

    private static void stevesCartsRecipes(RecipesEvent ev) {
        ev.mapRecipeID(
            ResourceLocation.fromNamespaceAndPath("stevescarts", "block/cart_assembler"),
            r
            -> new ShapedRecipeBuilder(
                   AnvilcraftCore.id("stevescarts_cart_assembler"),
                   r.value().getResultItem(RegistryAccess.EMPTY)
            )
                   .pattern("sls", "rCr", "scs")
                   .ingredient('C', "rftoolsbase:machine_frame")
                   .ingredient('s', "#c:ingots/steel")
                   .ingredient('c', "modern_industrialization:analog_circuit")
                   .ingredient('r', net.minecraft.world.item.Items.RAIL)
                   .ingredient('l', "railcraft:advanced_item_loader")
                   .build()
        );
    }

    private static void modernIndustrializationRecipes(RecipesEvent ev) {
        // TODO: add endgame recipes for these
        var toRemove = new String[] { "upgrade/packer/quantum/sword",
                                      "upgrade/packer/quantum/helmet",
                                      "upgrade/packer/quantum/chestplate",
                                      "upgrade/packer/quantum/leggings",
                                      "upgrade/packer/quantum/boots" };
        ev.removeRecipesMatching(r -> {
            var id = r.id();
            return id.getNamespace().equals("modern_industrialization")
         && Arrays.stream(toRemove).anyMatch(it -> id.getPath().equals(it));
        });
    }

    private static void placesRecipes(RecipesEvent ev) {
        ev.registerRecipe(new ShapelessRecipeBuilder(
            ResourceLocation.fromNamespaceAndPath("anvilcraft", "paper_from_paper_stack"),
            new ItemStack(net.minecraft.world.item.Items.PAPER, 2)
        ).ingredient("places:paper_stack").build());
        ev.registerRecipe(new ShapelessRecipeBuilder(
            ResourceLocation.fromNamespaceAndPath("anvilcraft", "paper_from_paper_stack_tall"),
            new ItemStack(net.minecraft.world.item.Items.PAPER, 4)
        ).ingredient("places:paper_stack_tall").build());
    }

    private static void addQuartzRecipes(RecipesEvent ev) {
        Map<ResourceLocation, String> quartzes = new HashMap<>();
        quartzes.put(ResourceLocation.withDefaultNamespace("quartz"), "smooth_quartz");
        quartzes.put(ResourceLocation.fromNamespaceAndPath("actuallyadditions", "black_quartz"), "smooth_black_quartz_block");

        for (Entry<ResourceLocation, String> entry : quartzes.entrySet()) {
            ItemStack stack = Util.stackFromRegistry(entry.getKey());
            stack.setCount(4);
            ev.registerRecipe(new ShapelessRecipeBuilder(
                    ResourceLocation.fromNamespaceAndPath("anvilcraft", entry.getKey().getPath()), 
                    stack
                )
                .ingredient(entry.getKey().getNamespace() + ":" + entry.getValue())
                .build()
            );
        }
    }

    private static void avaritiaRecipes(RecipesEvent ev) {
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_catalyst"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_ingot"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_helmet"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_chestplate"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_pants"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_boots"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_sword"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_axe"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_shovel"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_pickaxe"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_hoe"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_bow"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_crossbow"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_trident"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_shield"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_mace"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_umbrella"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "infinity_ring"));
        ev.removeRecipeID(ResourceLocation.fromNamespaceAndPath("avaritia", "enhancement_core"));
        ev.removeRecipesMatching(r -> r.id().getNamespace().equals("avaritia") && r.id().getPath().contains("creative"));
    }

    private static boolean projecteWhitelist(ResourceLocation id) {
        return id.getPath().startsWith("dm_")
            || id.getPath().startsWith("rm_")
            || id.getPath().startsWith("gem_")
            || id.getPath().startsWith("klein_star")
            || id.getPath().startsWith("conversions/")
            || id.getPath().endsWith("_block")
            || id.getPath().endsWith("alchemical_bag")
            || id.getPath().equals("alchemical_chest");
    }

}
