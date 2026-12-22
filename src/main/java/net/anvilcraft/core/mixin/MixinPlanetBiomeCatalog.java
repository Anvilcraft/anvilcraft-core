package net.anvilcraft.core.mixin;

import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import advRocketry.space.Planet;
import advRocketry.space.PlanetBiomeCatalog;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@Mixin(PlanetBiomeCatalog.class)
public class MixinPlanetBiomeCatalog {

    @Unique
    private static final TagKey<Biome> anvilcraft$TAG = TagKey.create(
        Registries.BIOME,
        ResourceLocation.fromNamespaceAndPath("anvilcraft", "planet_biomes/whitelist")
    );

    @Unique
    private static volatile Set<ResourceLocation> anvilcraft$whitelist = Set.of();
    
    @Inject(method = "starting", at = @At("TAIL"))
    private static void onLoad(ServerAboutToStartEvent event, CallbackInfo ci) {
        var registry = event.getServer().registryAccess().registryOrThrow(Registries.BIOME);
        anvilcraft$whitelist = registry.getTag(anvilcraft$TAG).stream()
            .flatMap(named -> named.stream())
            .flatMap(holder -> holder.unwrapKey().stream())
            .map(key -> key.location())
            .collect(Collectors.toUnmodifiableSet());
    }

    @WrapMethod(method = "select(LadvRocketry/space/Planet;Ljava/util/Random;Ljava/util/Collection;LadvRocketry/space/PlanetBiomeCatalog$Policy;)Ljava/util/List;")
    private static List<ResourceLocation> filter(Planet planet, Random random, Collection<PlanetBiomeCatalog.Entry> catalog, PlanetBiomeCatalog.Policy policy, Operation<List<ResourceLocation>> original) {
        if (anvilcraft$whitelist.isEmpty()) return original.call(planet, random, catalog, policy);
        var filteredCatalog = catalog.stream().filter(e -> anvilcraft$whitelist.contains(e.id())).toList();
        return original.call(planet, random, filteredCatalog, policy);
    }

}
