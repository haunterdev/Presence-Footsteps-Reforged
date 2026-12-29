package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import com.xy.presence_footsteps_reforged.util.Range;
import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class AcousticsJsonParser {
    private static final int ENGINEVERSION = 1;
    private static final Map<String, AcousticFactory> FACTORIES;

    static {
        Map<String, AcousticFactory> map = new HashMap<>();
        map.put("basic", VaryingAcoustic::fromJson);
        map.put("events", EventSelectorAcoustics::fromJson);
        map.put("simultaneous", SimultaneousAcoustic::fromJson);
        map.put("delayed", DelayedAcoustic::fromJson);
        map.put("probability", WeightedAcoustic::fromJson);
        map.put("chance", ChanceAcoustic::fromJson);
        FACTORIES = Collections.unmodifiableMap(map);
    }

    private Range defaultVolume = Range.exactly(1.0f);
    private Range defaultPitch = Range.exactly(1.0f);
    private final AcousticLibrary lib;
    private String soundRoot = "";

    public AcousticsJsonParser(AcousticLibrary lib) {
        this.lib = lib;
    }

    public void parse(Reader reader) {
        try {
            this.doParse(reader);
        } catch (JsonParseException e) {
            PresenceFootsteps.logger.error("Error whilst loading acoustics", e);
        }
    }

    private void doParse(Reader reader) throws JsonParseException {
        this.soundRoot = "";
        this.defaultVolume = Range.exactly(1.0f);
        this.defaultPitch = Range.exactly(1.0f);
        JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
        if (!"library".equals(json.get("type").getAsString())) {
            throw new JsonParseException("Invalid type: \"library\"");
        }
        if (json.get("engineversion").getAsInt() != ENGINEVERSION) {
            throw new JsonParseException("Unrecognised Engine version: " + ENGINEVERSION
                    + " expected, got " + json.get("engineversion").getAsInt());
        }
        if (!json.has("contents")) {
            throw new JsonParseException("Empty contents");
        }
        if (json.has("soundroot")) {
            this.soundRoot = json.get("soundroot").getAsString();
        }
        if (json.has("defaults")) {
            JsonObject defaults = json.getAsJsonObject("defaults");
            this.defaultVolume = this.defaultVolume.read("vol", defaults, this);
            this.defaultPitch = this.defaultPitch.read("pitch", defaults, this);
        }
        JsonObject contents = json.getAsJsonObject("contents");
        for (Map.Entry<String, JsonElement> element : contents.entrySet()) {
            this.lib.addAcoustic(element.getKey(), this.solveAcoustic(element.getValue(), "events"));
        }
    }

    public Acoustic solveAcoustic(JsonElement unsolved) throws JsonParseException {
        return this.solveAcoustic(unsolved, "basic");
    }

    private Acoustic solveAcoustic(JsonElement unsolved, String defaultUnassigned)
            throws JsonParseException {
        Acoustic ret = null;
        if (unsolved.isJsonObject()) {
            ret = this.solveAcousticsCompound(unsolved.getAsJsonObject(), defaultUnassigned);
        } else if (unsolved.isJsonArray()) {
            ret = SimultaneousAcoustic.of(unsolved.getAsJsonArray(), this);
        } else if (unsolved.isJsonPrimitive() && unsolved.getAsJsonPrimitive().isString()) {
            ret = VaryingAcoustic.of(unsolved.getAsString(), this);
        }
        if (ret == null) {
            throw new JsonParseException("Unresolved Json element:\r\n" + unsolved.toString());
        }
        return ret;
    }

    private Acoustic solveAcousticsCompound(JsonObject unsolved, String defaultUnassigned)
            throws JsonParseException {
        String type = unsolved.has("type") ? unsolved.get("type").getAsString() : defaultUnassigned;
        if (!FACTORIES.containsKey(type)) {
            throw new JsonParseException("Invalid type for acoustic `" + type + "`");
        }
        return FACTORIES.get(type).create(unsolved, this);
    }

    public Range getVolumeRange() {
        return this.defaultVolume;
    }

    public Range getPitchRange() {
        return this.defaultPitch;
    }

    public String getSoundName(String soundName) {
        if (soundName.charAt(0) != '@') {
            return this.soundRoot + soundName;
        }
        return soundName.replace("@", "");
    }

    public float getPercentage(JsonObject object, String param) {
        return object.get(param).getAsFloat() / 100.0f;
    }

    @FunctionalInterface
    public interface AcousticFactory {
        Acoustic create(JsonObject json, AcousticsJsonParser context);
    }
}
