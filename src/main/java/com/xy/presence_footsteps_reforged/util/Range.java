package com.xy.presence_footsteps_reforged.util;

import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.acoustics.AcousticsJsonParser;
import java.util.Random;

public class Range {
    public final float min;
    public final float max;

    public Range(float min, float max) {
        this.min = min;
        this.max = max;
    }

    public static Range exactly(float value) {
        return new Range(value, value);
    }

    public Range read(String name, JsonObject json, AcousticsJsonParser context) {
        float rmin = this.min;
        float rmax = this.max;
        if (json.has(name + "_min")) {
            rmin = context.getPercentage(json, name + "_min");
        }
        if (json.has(name + "_max")) {
            rmax = context.getPercentage(json, name + "_max");
        }
        if (json.has(name)) {
            rmin = rmax = context.getPercentage(json, name);
        }
        return new Range(rmin, rmax);
    }

    public float random(Random rand) {
        return MathUtil.randAB(rand, this.min, this.max);
    }

    public float on(float value) {
        return MathUtil.between(this.min, this.max, value);
    }
}
