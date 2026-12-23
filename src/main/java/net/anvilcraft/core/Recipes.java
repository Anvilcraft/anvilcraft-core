package net.anvilcraft.core;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.anvillib.recipe.RecipesEvent;
import net.anvilcraft.anvillib.recipe.ShapelessRecipeBuilder;
import net.anvilcraft.anvillib.serialization.ReflectedJavaOps;
import net.anvilcraft.core.embers.SerializedComponents;
import net.anvilcraft.core.embers.SerializedMixerRecipe;
import net.anvilcraft.core.embers.SerializedSmeltingRecipe;
import net.anvilcraft.core.embers.SerializedStampingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.LoadingModList;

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
        if (LoadingModList.get().getModFileById("embers") != null) {
            if (LoadingModList.get().getModFileById("botania") != null) {
                addSmeltingRecipe(ev, "anvilcraft:molten_manasteel", "botania:manasteel_ingot", "botania:manasteel_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_terrasteel", "botania:terrasteel_ingot", "botania:terrasteel_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_elementium", "botania:elementium_ingot", "botania:elementium_nugget");
            }
            if (LoadingModList.get().getModFileById("enderio") != null) {
                addSmeltingRecipe(ev, "anvilcraft:molten_conductive_iron", "enderio:conductive_alloy_ingot", "enderio:conductive_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_energetic_alloy", "enderio:energetic_alloy_ingot", "enderio:energetic_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_vibrant_alloy", "enderio:vibrant_alloy_ingot", "enderio:vibrant_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_redstone_alloy", "enderio:redstone_alloy_ingot", "enderio:redstone_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_pulsating_iron", "enderio:pulsating_alloy_ingot", "enderio:pulsating_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_dark_steel", "enderio:dark_steel_ingot", "enderio:dark_steel_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_soularium", "enderio:soularium_ingot", "enderio:soularium_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_end_steel", "enderio:end_steel_ingot", "enderio:end_steel_nugget");
            }
            if (LoadingModList.get().getModFileById("enderio_endergy") != null) {
                addSmeltingRecipe(ev, "anvilcraft:molten_crude_steel", "enderio_endergy:crude_steel_ingot", "enderio_endergy:crude_steel_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_crystalline_alloy", "enderio_endergy:crystalline_alloy_ingot", "enderio_endergy:crystalline_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_melodic_alloy", "enderio_endergy:melodic_alloy_ingot", "enderio_endergy:melodic_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_vivid_alloy", "enderio_endergy:vivid_alloy_ingot", "enderio_endergy:vivid_alloy_nugget");
                addSmeltingRecipe(ev, "anvilcraft:molten_stellar_alloy", "enderio_endergy:stellar_alloy_ingot", "enderio_endergy:stellar_alloy_nugget");
            }

            Object soulariumMixing = new SerializedMixerRecipe(
                new SerializedComponents.IFluid[] {
                    new SerializedComponents.FluidTag("c:molten_gold", 2),
                    new SerializedComponents.Fluid("embers:soul_crude", 2)
                }, 
                new SerializedComponents.Fluid("anvilcraft:molten_soularium", 2)
            );
            ev.registerRecipe(
                AnvilcraftCore.id("soularium_mixing"), 
                ev.createRecipe(soulariumMixing, ReflectedJavaOps.INSTANCE)
            );

            Object uruMixing = new SerializedMixerRecipe(
                new SerializedComponents.IFluid[] {
                    new SerializedComponents.FluidTag("c:molten_dawnstone", 2),
                    new SerializedComponents.Fluid("anvilcraft:molten_terrasteel", 2),
                    new SerializedComponents.Fluid("anvilcraft:molten_elementium", 2),
                    new SerializedComponents.Fluid("anvilcraft:molten_stellar_alloy", 2)
                }, 
                new SerializedComponents.Fluid("anvilcraft:molten_uru_alloy", 8)
            );
            ev.registerRecipe(
                AnvilcraftCore.id("uru_mixing"), 
                ev.createRecipe(uruMixing, ReflectedJavaOps.INSTANCE)
            );

            Object steelMixing = new SerializedMixerRecipe(
                new SerializedComponents.IFluid[] {
                    new SerializedComponents.Fluid("anvilcraft:molten_crude_steel", 2),
                    new SerializedComponents.Fluid("anvilcraft:molten_dark_steel", 2)
                }, 
                new SerializedComponents.Fluid("tfmg:molten_steel", 4)
            );
            ev.registerRecipe(
                AnvilcraftCore.id("steel_mixing"), 
                ev.createRecipe(steelMixing, ReflectedJavaOps.INSTANCE)
            );
        }
    }

    private static void addSmeltingRecipe(RecipesEvent ev, String fluid, String ingot, String nugget) {
        Object ingotMelting = new SerializedSmeltingRecipe(
            new SerializedComponents.Item(ingot), 
            new SerializedComponents.Fluid(fluid, 90)
        );
        ev.registerRecipe(
            AnvilcraftCore.id(ingot.replace(":", "_") + "_melting"), 
            ev.createRecipe(ingotMelting, ReflectedJavaOps.INSTANCE)
        );
        Object nuggetMelting = new SerializedSmeltingRecipe(
            new SerializedComponents.Item(nugget), 
            new SerializedComponents.Fluid(fluid, 10)
        );
        ev.registerRecipe(
            AnvilcraftCore.id(nugget.replace(":", "_") + "_melting"), 
            ev.createRecipe(nuggetMelting, ReflectedJavaOps.INSTANCE)
        );
        Object ingotStamping = new SerializedStampingRecipe(
            new SerializedComponents.Fluid(fluid, 90), 
            new SerializedComponents.Item(ingot), 
            new SerializedComponents.Item("embers:ingot_stamp")
        );
        ev.registerRecipe(
            AnvilcraftCore.id(ingot.replace(":", "_") + "_stamping"), 
            ev.createRecipe(ingotStamping, ReflectedJavaOps.INSTANCE)
        );
        Object nuggetStamping = new SerializedStampingRecipe(
            new SerializedComponents.Fluid(fluid, 10), 
            new SerializedComponents.Item(nugget), 
            new SerializedComponents.Item("embers:nugget_stamp")
        );
        ev.registerRecipe(
            AnvilcraftCore.id(nugget.replace(":", "_") + "_stamping"), 
            ev.createRecipe(nuggetStamping, ReflectedJavaOps.INSTANCE)
        );
    }
}
