package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;

public class SimultaneousAcoustic implements Acoustic {
    private final List<Acoustic> acoustics;

    public SimultaneousAcoustic(List<Acoustic> acoustics) {
        this.acoustics = Collections.unmodifiableList(new ArrayList<>(acoustics));
    }

    public static SimultaneousAcoustic of(JsonArray sim, AcousticsJsonParser context) {
        List<Acoustic> acoustics = new ArrayList<>(sim.size());
        for (JsonElement i : sim) {
            acoustics.add(context.solveAcoustic(i));
        }
        return new SimultaneousAcoustic(acoustics);
    }

    public static SimultaneousAcoustic fromJson(JsonObject json, AcousticsJsonParser context) {
        return SimultaneousAcoustic.of(json.getAsJsonArray("array"), context);
    }

    @Override
    public void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions) {
        for (Acoustic acoustic : this.acoustics) {
            acoustic.playSound(player, location, event, inputOptions);
        }
    }
}
