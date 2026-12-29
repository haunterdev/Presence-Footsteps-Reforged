package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import com.xy.presence_footsteps_reforged.world.Emitter;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.EntityLivingBase;

public class AcousticsPlayer implements AcousticLibrary {
    private final Map<String, Acoustic> acoustics = new HashMap<>();
    private final SoundPlayer player;

    public AcousticsPlayer(SoundPlayer player) {
        this.player = player;
    }

    @Override
    public void addAcoustic(String name, Acoustic acoustic) {
        this.acoustics.put(name, acoustic);
    }

    @Override
    public void playAcoustic(EntityLivingBase location, String acousticName, State event, Options inputOptions) {
        if (!Emitter.isEmitter(acousticName)) {
            return;
        }
        if (acousticName.contains(",")) {
            for (String fragment : new java.util.LinkedHashSet<>(java.util.Arrays.asList(acousticName.split(",")))) {
                String trimmed = fragment.trim();
                if (!trimmed.isEmpty()) {
                    this.playAcoustic(location, trimmed, event, inputOptions);
                }
            }
        } else if (!this.acoustics.containsKey(acousticName)) {
            PresenceFootsteps.logger.warn("Tried to play a missing acoustic: " + acousticName);
        } else {
            this.acoustics.get(acousticName).playSound(this.player, location, event, inputOptions);
        }
    }
}
