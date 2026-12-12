package net.anvilcraft.core;

import java.util.Set;

import com.teamremastered.endrem.item.JsonEye;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.core.eyes.GatherEyesEvent;

public class ModpackEyes {
    
    public static void register() {
        Bus.MAIN.register(GatherEyesEvent.class, ModpackEyes::onGatherEyes);
    }

    private static void onGatherEyes(GatherEyesEvent ev) {
        ev.eyes.clear();
        ev.replace = true;
        getModpackEyes(ev.eyes);
    }

    private static void getModpackEyes(Set<JsonEye> eyes) {
        eyes.add(new JsonEye("alec_eye", "epic"));
        eyes.add(new JsonEye("debug_eye", "common"));
        eyes.add(new JsonEye("realms_eye", "common"));
        eyes.add(new JsonEye("multiverse_eye", "common"));
        eyes.add(new JsonEye("chronos_eye", "epic"));
        eyes.add(new JsonEye("forged_eye", "common"));
        eyes.add(new JsonEye("mystical_eye", "common"));
        eyes.add(new JsonEye("olympian_eye", "common"));
        eyes.add(new JsonEye("sandworm_eye", "common"));
        eyes.add(new JsonEye("leviathan_eye", "epic"));
        eyes.add(new JsonEye("gargantos_eye", "epic"));
        eyes.add(new JsonEye("quasar_eye", "common"));
    }

}
