package net.anvilcraft.core.mixin;

import mods.railcraft.world.level.levelgen.structure.ComponentWorkshop;
import net.anvilcraft.core.Config;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ComponentWorkshop.class)
public class MixinComponentWorkshop {
    @Inject(method = "addBuildingToPool", at = @At("HEAD"), cancellable = true)
    private static void onAddBuildingToPool(
        Registry<StructureTemplatePool>  templatePoolRegistry,
        Registry<StructureProcessorList> processorListRegistry,
        ResourceLocation                 templatePoolName,
        ResourceLocation                 newStructureName,
        int                              frequency,
        CallbackInfo                     ci
    ) {
        if (Config.MODPACK_MODE.get()) { ci.cancel(); }
    }
}