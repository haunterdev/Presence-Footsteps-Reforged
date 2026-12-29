package com.xy.presence_footsteps_reforged.sound;

import java.util.Locale;

public enum State {
    STAND(null),
    WALK(null),
    WANDER(null),
    SWIM(null),
    RUN(WALK),
    JUMP(WANDER),
    LAND(RUN),
    CLIMB(WALK),
    CLIMB_RUN(RUN),
    DOWN(WALK),
    DOWN_RUN(RUN),
    UP(WALK),
    UP_RUN(RUN);

    private final State destination;
    private final String jsonName;

    State(State dest) {
        this.destination = dest == null ? this : dest;
        this.jsonName = this.name().toLowerCase(Locale.ROOT);
    }

    public String getName() {
        return this.jsonName;
    }

    public boolean canTransition() {
        return this.destination != this;
    }

    public State getTransitionDestination() {
        return this.destination;
    }

    public boolean isExtraLoud() {
        return this == RUN || this == JUMP || this.destination == RUN;
    }
}
