package net.anvilcraft.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import earth.terrarium.adastra.api.planets.Planet;
import earth.terrarium.adastra.common.config.AdAstraConfig;
import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import earth.terrarium.adastra.common.menus.PlanetsMenu;
import earth.terrarium.adastra.common.utils.ModUtils;
import net.anvilcraft.core.adastra.SpaceTravelUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Mixin(ModUtils.class)
public class MixinAdAstraModUtils {

    @Overwrite
    public static boolean canTeleportToPlanet(Player player, Planet targetPlanet) {
      if (!(player.containerMenu instanceof PlanetsMenu)) {
         return false;
      } else if (!player.isCreative() && !player.isSpectator() && !player.hasPermissions(2)) {
         String[] planets = AdAstraConfig.disabledPlanets.split(",");

         for(String planet : planets) {
            if (planet.equals(targetPlanet.dimension().location().toString())) {
               return false;
            }
         }

         Entity var8 = player.getVehicle();
         if (var8 instanceof Rocket) {
            Rocket rocket = (Rocket)var8;
            if (rocket.getY() < (double)AdAstraConfig.atmosphereLeave) {
               return false;
            } else {
               return SpaceTravelUtil.canTravel(rocket.tier(), player.level(), targetPlanet);
            }
         } else {
            return false;
         }
      } else {
         return true;
      }
   }
    
}
