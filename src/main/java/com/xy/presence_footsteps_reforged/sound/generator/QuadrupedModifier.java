package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.sound.State;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;

public class QuadrupedModifier extends Modifier<TerrestrialStepSoundGenerator> {
    private int hoof = 0;
    private float nextWalkDistanceMultiplier = 0.05f;
    private final Random rand = new Random();

    @Override
    protected void stepped(TerrestrialStepSoundGenerator generator, EntityLivingBase ply, State event) {
        if (this.hoof == 0 || this.hoof == 2) {
            this.nextWalkDistanceMultiplier = this.rand.nextFloat();
        }
        this.hoof = (this.hoof + 1) % 3;
        if (event == State.WALK) {
            generator.produceStep(ply, event);
        }
    }

    @Override
    protected float reevaluateDistance(State event, float distance) {
        if (event == State.WALK) {
            float overallMultiplier = 0.925f;
            float pond = this.nextWalkDistanceMultiplier;
            pond *= pond;
            pond *= 0.2f;
            if (this.hoof == 1 || this.hoof == 3) {
                return distance * pond * overallMultiplier;
            }
            return distance * (1.0f - pond) * overallMultiplier;
        }
        if (event == State.RUN && this.hoof == 0) {
            return distance * 0.8f;
        }
        if (event == State.RUN) {
            return distance * 0.3f;
        }
        return distance;
    }
}
