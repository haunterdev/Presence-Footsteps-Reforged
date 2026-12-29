package com.xy.presence_footsteps_reforged.util;

import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.Options;
import java.util.Random;

public class Period implements Options {
    public static final Period ZERO = new Period(0L, 0L);

    private final long min;
    private final long max;

    public Period(long min, long max) {
        this.min = min;
        this.max = max;
    }

    public static Period of(long value) {
        return of(value, value);
    }

    public static Period of(long min, long max) {
        return min == max && max == 0L ? ZERO : new Period(min, max);
    }

    public static Period fromJson(JsonObject json, String key) {
        if (json.has(key)) {
            return Period.of(json.get(key).getAsLong());
        }
        long minVal = json.has(key + "_min") ? json.get(key + "_min").getAsLong() : 0L;
        long maxVal = json.has(key + "_max") ? json.get(key + "_max").getAsLong() : 0L;
        return Period.of(minVal, maxVal);
    }

    public float random(Random rand) {
        return MathUtil.randAB(rand, this.min, this.max);
    }

    public float on(float value) {
        return MathUtil.between(this.min, this.max, value);
    }

    @Override
    public boolean containsKey(String option) {
        return "delay_min".equals(option) || "delay_max".equals(option);
    }

    @Override
    public float get(String option) {
        return "delay_min".equals(option) ? (float) this.min
                : ("delay_max".equals(option) ? (float) this.max : 0.0f);
    }
}
