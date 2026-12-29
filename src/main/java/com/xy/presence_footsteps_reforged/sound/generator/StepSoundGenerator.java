package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.sound.Isolator;
import net.minecraft.entity.EntityLivingBase;

public interface StepSoundGenerator {
    MotionTracker getMotionTracker();

    boolean generateFootsteps(EntityLivingBase entity);

    void setIsolator(Isolator isolator);

    boolean isInactive();
}
