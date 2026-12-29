package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.world.Association;
import net.minecraft.entity.EntityLivingBase;

public interface AcousticLibrary {
    void addAcoustic(String name, Acoustic acoustic);

    default void playAcoustic(Association association, State event, Options options) {
        this.playAcoustic(association.getSource(), association.getAcousticName(), event, options);
        if (Options.WET_VOLUME_OPTIONS.get("volume_percentage") > 0.1f) {
            this.playAcoustic(association.getSource(), association.getWetAcousticName(),
                    event, options.and(Options.WET_VOLUME_OPTIONS));
        }
    }

    void playAcoustic(EntityLivingBase location, String acousticName, State event, Options inputOptions);
}
