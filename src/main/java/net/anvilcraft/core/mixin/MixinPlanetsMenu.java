package net.anvilcraft.core.mixin;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import earth.terrarium.adastra.api.planets.Planet;
import earth.terrarium.adastra.common.menus.PlanetsMenu;
import earth.terrarium.adastra.common.planets.AdAstraData;
import net.anvilcraft.core.adastra.SpaceTravelUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

@Mixin(PlanetsMenu.class)
public abstract class MixinPlanetsMenu extends AbstractContainerMenu {

    protected MixinPlanetsMenu(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Final
    @Shadow
    protected Set<ResourceLocation> disabledPlanets;

    @Overwrite
    public List<Planet> getSortedPlanets() {
        PlanetsMenu self = (PlanetsMenu)(Object)this;
        return AdAstraData
            .planets()
            .values()
            .stream()
            .filter((planet) -> !this.disabledPlanets.contains(planet.dimension().location()))
            .filter((planet) -> SpaceTravelUtil.canTravel(self.tier(), self.player().level(), planet))
            .sorted(Comparator.comparingInt(Planet::tier).thenComparing((p) -> self.getPlanetName(p.dimension()).getString()))
            .toList();
   }
    
}
