package com.xy.presence_footsteps_reforged.mixin;

import com.xy.presence_footsteps_reforged.sound.SoundEngine;
import com.xy.presence_footsteps_reforged.sound.StepSoundSource;
import com.xy.presence_footsteps_reforged.sound.generator.StepSoundGenerator;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity implements StepSoundSource {
    private final StepSoundSource stepSoundSource =
            new StepSoundSource.Container((EntityLivingBase) (Object) this);

    public MixinEntityLivingBase(World worldIn) {
        super(worldIn);
    }

    @Override
    public Optional<StepSoundGenerator> getStepGenerator(SoundEngine engine) {
        return this.stepSoundSource.getStepGenerator(engine);
    }
}
