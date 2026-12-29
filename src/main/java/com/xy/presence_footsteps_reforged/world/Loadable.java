package com.xy.presence_footsteps_reforged.world;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.Map;

public interface Loadable {
    Gson GSON = new Gson();

    void add(String key, String value);

    default void load(Reader reader) {
        JsonObject json = GSON.fromJson(reader, JsonObject.class);
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            this.add(entry.getKey(), entry.getValue().getAsString());
        }
    }
}
