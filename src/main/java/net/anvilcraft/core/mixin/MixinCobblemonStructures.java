package net.anvilcraft.core.mixin;

import com.cobblemon.mod.common.world.CobblemonStructures;
import net.anvilcraft.core.Config;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CobblemonStructures.class)
public class MixinCobblemonStructures {
    @Inject(
        method =
            "addBuildingToPool(Lnet/minecraft/core/Registry;Lnet/minecraft/core/Registry;Lnet/"
          + "minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;ILnet/"
          + "minecraft/world/level/levelgen/structure/pools/StructureTemplatePool$Projection;Lnet/"
          + "minecraft/resources/ResourceKey;Z)V",
        at          = @At("HEAD"),
        cancellable = true
    )
    private void
    onAddBuildingsToPool(
        Registry<StructureTemplatePool>     templatePoolRegistry,
        Registry<StructureProcessorList>    processorListRegistry,
        ResourceLocation                    poolRL,
        ResourceLocation                    nbtPieceRL,
        int                                 weight,
        StructureTemplatePool.Projection    projection,
        ResourceKey<StructureProcessorList> processorListKey,
        boolean                             shouldUseLegacySingePoolElement,
        CallbackInfo                        ci
    ) {
        if (Config.MODPACK_MODE.get()) { ci.cancel(); }
    }
}
