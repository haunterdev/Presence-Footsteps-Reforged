package com.xy.presence_footsteps_reforged.world;

import net.minecraft.util.ResourceLocation;

public interface Index<K, V> extends Loadable {
    V lookup(K key);

    boolean contains(ResourceLocation key);
}
