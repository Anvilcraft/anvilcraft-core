package net.anvilcraft.core.eyes;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.teamremastered.endrem.item.JsonEye;

public class GatherEyesEvent {
    
    public Set<JsonEye> eyes;
    public boolean replace = false;

    public GatherEyesEvent(Collection<JsonEye> initial) {
        this.eyes = new HashSet<>(initial);
    }

}
