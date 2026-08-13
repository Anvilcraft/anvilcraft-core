package net.anvilcraft.core;

import net.anvilcraft.anvillib.client.RecoloredFluidExtension;
import net.anvilcraft.anvillib.event.Bus;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = AnvilcraftCore.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AnvilcraftCore.MODID, value = Dist.CLIENT)
public class AnvilcraftCoreClient {
    public AnvilcraftCoreClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        Bus.MAIN.register(RegisterClientExtensionsEvent.class, (ev) -> {
            for (ResourceLocation id : Fluids.FLUID_TINTS.keySet()) {
                AnvilcraftCore.LOGGER.warn(id.toString());
                RecoloredFluidExtension ext = new RecoloredFluidExtension(AnvilcraftCore.id("block/molten"), Fluids.FLUID_TINTS.get(id));
                ev.registerFluidType(ext, Fluids.FLUID_TYPES.get(id));
            }
        });
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {}
}
