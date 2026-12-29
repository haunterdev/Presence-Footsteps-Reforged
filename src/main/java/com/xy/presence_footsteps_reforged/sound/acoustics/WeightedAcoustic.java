package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;

public class WeightedAcoustic implements Acoustic {
    private final List<Acoustic> theAcoustics;
    private final float[] probabilityThresholds;

    public WeightedAcoustic(List<Acoustic> theAcoustics, float[] probabilityThresholds) {
        this.theAcoustics = Collections.unmodifiableList(new ArrayList<>(theAcoustics));
        this.probabilityThresholds = probabilityThresholds;
    }

    public static WeightedAcoustic of(List<Acoustic> acoustics, List<Integer> weights) {
        List<Acoustic> theAcoustics = new ArrayList<>(acoustics);
        float[] probabilityThresholds = new float[acoustics.size() - 1];
        float total = 0.0f;
        for (int i = 0; i < weights.size(); i++) {
            if (weights.get(i) < 0) {
                throw new IllegalArgumentException("A probability weight can't be negative");
            }
            total += (float) weights.get(i);
        }
        for (int i = 0; i < weights.size() - 1; i++) {
            probabilityThresholds[i] = (float) weights.get(i) / total;
        }
        return new WeightedAcoustic(theAcoustics, probabilityThresholds);
    }

    public static Acoustic fromJson(JsonObject json, AcousticsJsonParser context) {
        List<Integer> weights = new ArrayList<>();
        List<Acoustic> acoustics = new ArrayList<>();
        JsonArray sim = json.getAsJsonArray("array");
        Iterator<JsonElement> iter = sim.iterator();
        while (iter.hasNext()) {
            JsonElement subElement = iter.next();
            weights.add(subElement.getAsInt());
            if (!iter.hasNext()) {
                throw new JsonParseException("Probability has odd number of children!");
            }
            subElement = iter.next();
            acoustics.add(context.solveAcoustic(subElement));
        }
        return WeightedAcoustic.of(acoustics, weights);
    }

    @Override
    public void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions) {
        float rand = player.getRNG().nextFloat();
        int marker;
        for (marker = 0; marker < this.probabilityThresholds.length
                && this.probabilityThresholds[marker] < rand; marker++) {
        }
        this.theAcoustics.get(marker).playSound(player, location, event, inputOptions);
    }
}
