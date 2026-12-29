package com.xy.presence_footsteps_reforged.sound.generator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class MineLP {
    public static boolean hasPonies() {
        return false;
    }

    public static Locomotion getLocomotion(Entity entity, Locomotion fallback) {
        return fallback;
    }

    public static Locomotion getLocomotion(EntityPlayer ply) {
        return Locomotion.BIPED;
    }
}
