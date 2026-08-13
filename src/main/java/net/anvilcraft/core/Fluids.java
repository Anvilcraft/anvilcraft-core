package net.anvilcraft.core;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class Fluids {

    public static Map<ResourceLocation, DeferredHolder<FluidType, FluidType>> FLUID_TYPES = new HashMap<>();
    public static Map<ResourceLocation, DeferredHolder<Fluid, Fluid>> FLUIDS_STILL = new HashMap<>();
    public static Map<ResourceLocation, DeferredHolder<Fluid, Fluid>> FLUIDS_FLOWING = new HashMap<>();
    public static Map<ResourceLocation, Integer> FLUID_TINTS = new HashMap<>();

    public static void addMoltenFluid(String name, int tint) {
        ResourceLocation id = AnvilcraftCore.id("molten_" + name);
        FLUID_TINTS.put(id, tint);
        FLUID_TYPES.put(id, AnvilcraftCore.FLUID_TYPES.register(id.getPath(), () -> {
            return new FluidType(FluidType.Properties
                .create()
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            );
        }));
        BaseFlowingFluid.Properties properties = new BaseFlowingFluid.Properties(
            FLUID_TYPES.get(id), 
            () -> FLUIDS_STILL.get(id).get(), 
            () -> FLUIDS_FLOWING.get(id).get()
        );
        FLUIDS_STILL.put(id, AnvilcraftCore.FLUIDS.register(id.getPath(), () -> new BaseFlowingFluid.Source(properties)));
        FLUIDS_FLOWING.put(id, AnvilcraftCore.FLUIDS.register(id.getPath() + "_flowing", () -> new BaseFlowingFluid.Flowing(properties)));
    }

    public static void init() {
        addMoltenFluid("manasteel", 0xFF1E5DE0);
        addMoltenFluid("terrasteel", 0xFF5FD327);
        addMoltenFluid("elementium", 0xFFED349A);
        addMoltenFluid("conductive_iron", 0xFFD9ADA7);
        addMoltenFluid("energetic_alloy", 0xFFD76801);
        addMoltenFluid("vibrant_alloy", 0xFF90AF28);
        addMoltenFluid("redstone_alloy", 0xFFDA4343);
        addMoltenFluid("pulsating_iron", 0xFF80F69B);
        addMoltenFluid("dark_steel", 0xFF363636);
        addMoltenFluid("soularium", 0xFF52391D);
        addMoltenFluid("end_steel", 0xFFE9F4B4);
        addMoltenFluid("crude_steel", 0xFF9C9692);
        addMoltenFluid("crystalline_alloy", 0xFF6DC0C0);
        addMoltenFluid("melodic_alloy", 0xFFCE8ACE);
        addMoltenFluid("vivid_alloy", 0xFF55C7E4);
        addMoltenFluid("stellar_alloy", 0xFFFCFCB2);
        addMoltenFluid("uru_alloy", 0xFFD3AF37);
    }

    
}
