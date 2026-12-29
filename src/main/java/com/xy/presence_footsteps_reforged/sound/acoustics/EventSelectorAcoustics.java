package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.google.gson.JsonObject;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.EntityLivingBase;

public class EventSelectorAcoustics implements Acoustic {
    private final Map<State, Acoustic> pairs;

    public EventSelectorAcoustics(Map<State, Acoustic> pairs) {
        this.pairs = pairs;
    }

    public static EventSelectorAcoustics fromJson(JsonObject json, AcousticsJsonParser context) {
        Map<State, Acoustic> pairs = new HashMap<>();
        for (State i : State.values()) {
            String eventName = i.getName();
            if (!json.has(eventName)) {
                continue;
            }
            pairs.put(i, context.solveAcoustic(json.get(eventName)));
        }
        return new EventSelectorAcoustics(pairs);
    }

    @Override
    public void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions) {
        if (this.pairs.containsKey(event)) {
            this.pairs.get(event).playSound(player, location, event, inputOptions);
        } else if (event.canTransition()) {
            this.playSound(player, location, event.getTransitionDestination(), inputOptions);
        }
    }
}
