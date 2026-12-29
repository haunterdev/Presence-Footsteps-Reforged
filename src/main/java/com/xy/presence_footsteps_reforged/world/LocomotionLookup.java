package com.xy.presence_footsteps_reforged.world;

import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import com.xy.presence_footsteps_reforged.sound.generator.Locomotion;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class LocomotionLookup implements Index<Entity, Locomotion> {
    private final Map<ResourceLocation, Locomotion> values = new LinkedHashMap<>();

    @Override
    public Locomotion lookup(Entity key) {
        if (key instanceof EntityPlayer) {
            return Locomotion.forPlayer((EntityPlayer) key, Locomotion.NONE);
        }
        ResourceLocation id = net.minecraft.entity.EntityList.getKey(key.getClass());
        return Locomotion.forLiving(key, this.values.getOrDefault(id, Locomotion.BIPED));
    }

    @Override
    public void add(String key, String value) {
        ResourceLocation id = new ResourceLocation(key);
        if (!ForgeRegistries.ENTITIES.containsKey(id)) {
            PresenceFootsteps.logger.warn("Locomotion registered for unknown entity type " + id);
        }
        this.values.put(id, Locomotion.byName(value.toUpperCase()));
    }

    @Override
    public boolean contains(ResourceLocation key) {
        return this.values.containsKey(key);
    }
}
