package com.xy.presence_footsteps_reforged.sound;

import com.xy.presence_footsteps_reforged.config.Variator;
import com.xy.presence_footsteps_reforged.sound.acoustics.AcousticLibrary;
import com.xy.presence_footsteps_reforged.sound.generator.Locomotion;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import com.xy.presence_footsteps_reforged.sound.player.StepSoundPlayer;
import com.xy.presence_footsteps_reforged.world.Index;
import com.xy.presence_footsteps_reforged.world.Lookup;
import com.xy.presence_footsteps_reforged.world.Solver;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;

public interface Isolator {
    AcousticLibrary getAcoustics();

    Solver getSolver();

    Index<Entity, Locomotion> getLocomotionMap();

    Lookup<Class<? extends Entity>> getGolemMap();

    Lookup<IBlockState> getBlockMap();

    Lookup<SoundType> getPrimitiveMap();

    SoundPlayer getSoundPlayer();

    StepSoundPlayer getStepPlayer();

    Variator getVariator();
}
