package net.anvilcraft.core.adastra;

import earth.terrarium.adastra.api.planets.Planet;
import earth.terrarium.adastra.api.planets.PlanetApi;
import net.anvilcraft.core.Config;
import net.minecraft.world.level.Level;

public class SpaceTravelUtil {

    public static boolean canTravel(int tier, Level current, Planet target) {
        if (!Config.ADASTRA_TWEAKS.getAsBoolean()) {
            return tier >= target.tier();
        } else {
            Planet planet = PlanetApi.API.getPlanet(current);
            if (planet == null) return false;
            int tierGap = Math.abs(planet.tier() - target.tier());
            if (tierGap >= tier) return false;
            if (planet.solarSystem().equals(target.solarSystem())) return true;
            return tier >= Config.ADASTRA_INTERSTELLAR_TIER.getAsInt();
        }
    }
    
}
