package com.xy.presence_footsteps_reforged.world;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class GolemLookup implements Lookup<Class<? extends Entity>> {
    private final Map<String, Map<ResourceLocation, String>> substrates = new LinkedHashMap<>();

    @Override
    public String getAssociation(Class<? extends Entity> key, String substrate) {
        ResourceLocation id = net.minecraft.entity.EntityList.getKey(key);
        if (id == null) {
            return Emitter.UNASSIGNED;
        }
        Map<ResourceLocation, String> primitives = this.substrates.get(substrate);
        if (primitives == null) {
            primitives = this.substrates.get("");
        }
        if (primitives == null) {
            return Emitter.UNASSIGNED;
        }
        return primitives.getOrDefault(id, Emitter.UNASSIGNED);
    }

    @Override
    public Set<String> getSubstrates() {
        return this.substrates.keySet();
    }

    @Override
    public void add(String key, String value) {
        String[] split = key.trim().split("@");
        String primitive = split[0];
        String substrate = split.length > 1 ? split[1] : "";
        this.substrates.computeIfAbsent(substrate, s -> new HashMap<>())
                .put(new ResourceLocation(primitive), value);
    }

    @Override
    public boolean contains(Class<? extends Entity> key) {
        ResourceLocation primitive = net.minecraft.entity.EntityList.getKey(key);
        if (primitive == null) {
            return false;
        }
        for (Map<ResourceLocation, String> primitives : this.substrates.values()) {
            if (primitives.containsKey(primitive)) {
                return true;
            }
        }
        return false;
    }
}
