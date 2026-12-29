package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import net.minecraft.entity.EntityLivingBase;

public class ChanceAcoustic implements Acoustic {
    private final Acoustic acoustic;
    private final float probability;

    public ChanceAcoustic(Acoustic acoustic, float probability) {
        this.acoustic = acoustic;
        this.probability = probability;
    }

    public static Acoustic fromJson(JsonObject json, AcousticsJsonParser context) {
        Acoustic acoustic = context.solveAcoustic(json.get("acoustic"));
        float probability = json.get("probability").getAsFloat();
        return new ChanceAcoustic(acoustic, probability);
    }

    @Override
    public void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions) {
        float rand = player.getRNG().nextFloat();
        if (rand * 100.0f <= this.probability) {
            this.acoustic.playSound(player, location, event, inputOptions);
        }
    }
}
