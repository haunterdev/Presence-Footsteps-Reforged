package com.xy.presence_footsteps_reforged.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public interface Lookup<T> extends Loadable {
    String EMPTY_SUBSTRATE = "";
    String CARPET_SUBSTRATE = "carpet";
    String WET_SUBSTRATE = "wet";
    String FENCE_SUBSTRATE = "bigger";
    String FOLIAGE_SUBSTRATE = "foliage";
    String MESSY_SUBSTRATE = "messy";

    String getAssociation(T key, String substrate);

    Set<String> getSubstrates();

    default Map<String, String> getAssociations(T state) {
        Map<String, String> result = new HashMap<>();
        for (String substrate : this.getSubstrates()) {
            String association = this.getAssociation(state, substrate);
            if (Emitter.isResult(association)) {
                result.put(substrate, association);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    boolean contains(T key);
}
