package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.sound.State;
import net.minecraft.entity.EntityLivingBase;

public class Modifier<T extends StepSoundGenerator> {
    protected void stepped(T generator, EntityLivingBase ply, State event) {
    }

    protected float reevaluateDistance(State event, float distance) {
        return distance;
    }
}
