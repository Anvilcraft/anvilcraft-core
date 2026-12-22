package net.anvilcraft.core.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import earth.terrarium.adastra.api.planets.Planet;
import earth.terrarium.adastra.client.components.LabeledImageButton;
import earth.terrarium.adastra.client.screens.PlanetsScreen;
import earth.terrarium.adastra.common.compat.cadmus.CadmusIntegration;
import earth.terrarium.adastra.common.menus.PlanetsMenu;
import net.anvilcraft.core.adastra.SpaceTravelUtil;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

@Mixin(PlanetsScreen.class)
public abstract class MixinPlanetsScreen extends AbstractContainerScreen<PlanetsMenu> {

    public MixinPlanetsScreen(PlanetsMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Final
    @Shadow
    private List<Button> buttons;
    @Shadow
    private int pageIndex;
    @Shadow
    private ResourceLocation selectedSolarSystem;
    @Shadow
    private Planet selectedPlanet;
    @Final
    @Mutable
    @Shadow
    private boolean hasMultipleSolarSystems;
    
    @Inject(method = "<init>", at = @At("TAIL"))
    public void onInit(PlanetsMenu menu, Inventory playerInventory, Component title, CallbackInfo ci) {
        this.hasMultipleSolarSystems = true;
        this.pageIndex = 0;
    }

    @Overwrite
    public void createPlanetButtons() {
        for(Planet planet : ((PlanetsMenu)this.menu).getSortedPlanets()) {
         if (CadmusIntegration.cadmusLoaded()) {
            CadmusIntegration.addClientListeners(planet.dimension());
         }

         if (!planet.isSpace() && SpaceTravelUtil.canTravel(((PlanetsMenu)this.menu).tier(), ((PlanetsMenu)this.menu).player().level(), planet) && planet.solarSystem().equals(this.selectedSolarSystem)) {
            this.buttons.add((Button)this.addWidget(new LabeledImageButton(10, 0, 99, 20, PlanetsScreen.BUTTON_SPRITES, (b) -> {
               this.pageIndex = 2;
               this.selectedPlanet = planet;
               this.rebuildWidgets();
            }, ((PlanetsMenu)this.menu).getPlanetName(planet.dimension()))));
         }
      }
    }

}
