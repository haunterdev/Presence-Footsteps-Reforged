package com.xy.presence_footsteps_reforged.config;

import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;

public enum EntitySelector implements Predicate<Entity> {
    ALL {
        @Override
        public boolean test(Entity e) {
            return true;
        }
    },
    PLAYERS_AND_HOSTILES {
        @Override
        public boolean test(Entity e) {
            return e instanceof EntityPlayer || e instanceof IMob;
        }
    },
    PLAYERS_ONLY {
        @Override
        public boolean test(Entity e) {
            return e instanceof EntityPlayer;
        }
    };

    public static final EntitySelector[] VALUES = EntitySelector.values();
}
