package com.xy.presence_footsteps_reforged.sound;

import com.xy.presence_footsteps_reforged.sound.generator.Locomotion;
import com.xy.presence_footsteps_reforged.sound.generator.StepSoundGenerator;
import java.util.Optional;
import net.minecraft.entity.EntityLivingBase;

public interface StepSoundSource {
    Optional<StepSoundGenerator> getStepGenerator(SoundEngine engine);

    final class Container implements StepSoundSource {
        private Locomotion locomotion;
        private Optional<StepSoundGenerator> stepSoundGenerator;
        private final EntityLivingBase entity;

        public Container(EntityLivingBase entity) {
            this.entity = entity;
        }

        @Override
        public Optional<StepSoundGenerator> getStepGenerator(SoundEngine engine) {
            Locomotion loco = engine.getLocomotion(this.entity);
            if (this.stepSoundGenerator == null || loco != this.locomotion) {
                this.locomotion = loco;
                this.stepSoundGenerator = loco.supplyGenerator();
            }
            return this.stepSoundGenerator;
        }
    }
}
