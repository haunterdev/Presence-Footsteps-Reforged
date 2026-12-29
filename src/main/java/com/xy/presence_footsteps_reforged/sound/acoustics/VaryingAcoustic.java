package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import com.xy.presence_footsteps_reforged.util.Range;
import net.minecraft.entity.EntityLivingBase;

public class VaryingAcoustic implements Acoustic {
    private final String soundName;
    private final Range volume;
    private final Range pitch;

    public VaryingAcoustic(String soundName, Range volume, Range pitch) {
        this.soundName = soundName;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static VaryingAcoustic of(String name, AcousticsJsonParser context) {
        return new VaryingAcoustic(context.getSoundName(name),
                context.getVolumeRange(), context.getPitchRange());
    }

    public static VaryingAcoustic fromJson(JsonObject json, AcousticsJsonParser context) {
        return new VaryingAcoustic(
                context.getSoundName(json.get("name").getAsString()),
                context.getVolumeRange().read("vol", json, context),
                context.getPitchRange().read("pitch", json, context));
    }

    @Override
    public void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions) {
        playSound(this.soundName, this.volume, this.pitch, Options.EMPTY,
                player, location, inputOptions);
    }

    static void playSound(String soundName, Range volume, Range pitch, Options options,
                          SoundPlayer player, EntityLivingBase location, Options inputOptions) {
        if (soundName.isEmpty()) {
            return;
        }
        float finalVolume = inputOptions.containsKey("gliding_volume")
                ? volume.on(inputOptions.get("gliding_volume"))
                : volume.random(player.getRNG());
        float finalPitch = inputOptions.containsKey("gliding_pitch")
                ? pitch.on(inputOptions.get("gliding_pitch"))
                : pitch.random(player.getRNG());
        player.playSound(location, soundName, finalVolume, finalPitch, options.and(inputOptions));
    }
}
