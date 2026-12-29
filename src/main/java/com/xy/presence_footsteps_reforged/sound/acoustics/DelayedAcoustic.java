package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import com.xy.presence_footsteps_reforged.util.Period;
import com.xy.presence_footsteps_reforged.util.Range;
import net.minecraft.entity.EntityLivingBase;

public class DelayedAcoustic implements Acoustic {
    private final String soundName;
    private final Range volume;
    private final Range pitch;
    private final Period delay;

    public DelayedAcoustic(String soundName, Range volume, Range pitch, Period delay) {
        this.soundName = soundName;
        this.volume = volume;
        this.pitch = pitch;
        this.delay = delay;
    }

    public static DelayedAcoustic fromJson(JsonObject json, AcousticsJsonParser context) {
        return new DelayedAcoustic(
                context.getSoundName(json.get("name").getAsString()),
                context.getVolumeRange().read("vol", json, context),
                context.getPitchRange().read("pitch", json, context),
                Period.fromJson(json, "delay"));
    }

    @Override
    public void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions) {
        VaryingAcoustic.playSound(this.soundName, this.volume, this.pitch, this.delay,
                player, location, inputOptions);
    }
}
