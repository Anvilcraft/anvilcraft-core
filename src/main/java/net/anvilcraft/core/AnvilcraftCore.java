package net.anvilcraft.core;

import com.mojang.logging.LogUtils;
import net.anvilcraft.anvillib.event.AddModResourcepacksEvent;
import net.anvilcraft.anvillib.event.Bus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import org.slf4j.Logger;

@Mod(AnvilcraftCore.MODID)
public class AnvilcraftCore {
    public static final String MODID  = "anvilcraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS   = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB =
        CREATIVE_MODE_TABS.register(
            "example_tab",
            ()
                -> CreativeModeTab.builder()
                       .title(Component.translatable("itemGroup.anvilcraft"))
                       .withTabsBefore(CreativeModeTabs.COMBAT)
                       .icon(() -> Blocks.ANVIL.asItem().getDefaultInstance())
                       .displayItems((parameters, output) -> { Items.addToCreativeTab(output); })
                       .build()
        );

    public AnvilcraftCore(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        Items.init();
        Fluids.init();

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);

        modContainer.registerConfig(ModConfig.Type.STARTUP, Config.STARTUP);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.COMMON);

        if (Config.MODPACK_MODE.get()) {
            ModpackEyes.register();
        }

        Bus.MAIN.register(AddModResourcepacksEvent.class, (event) -> {
            if (Config.MODPACK_MODE.get()) { event.add(MODID, "modpack"); }
        });

        Recipes.init();
        ModpackRecipes.init();
    }

    private void commonSetup(FMLCommonSetupEvent event) {}

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {}

    // This method exists solely because someone at NeoForge thought it was smart to enforce that
    // every class on the event bus must have at least one method with @SubscribeEvent on it.  Since
    // there are naturally no event handlers in here, but mods are always on the event bus, we need
    // to introduce this completely pointless function.  Great API design!
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {}

    public static ResourceLocation id(String id) {
        return ResourceLocation.fromNamespaceAndPath(MODID, id);
    }
}
