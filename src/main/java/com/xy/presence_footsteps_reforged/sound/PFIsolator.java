package com.xy.presence_footsteps_reforged.sound;

import com.xy.presence_footsteps_reforged.config.Variator;
import com.xy.presence_footsteps_reforged.sound.acoustics.AcousticLibrary;
import com.xy.presence_footsteps_reforged.sound.acoustics.AcousticsPlayer;
import com.xy.presence_footsteps_reforged.sound.generator.Locomotion;
import com.xy.presence_footsteps_reforged.sound.player.ImmediateSoundPlayer;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import com.xy.presence_footsteps_reforged.sound.player.StepSoundPlayer;
import com.xy.presence_footsteps_reforged.world.GolemLookup;
import com.xy.presence_footsteps_reforged.world.Index;
import com.xy.presence_footsteps_reforged.world.LocomotionLookup;
import com.xy.presence_footsteps_reforged.world.Lookup;
import com.xy.presence_footsteps_reforged.world.PFSolver;
import com.xy.presence_footsteps_reforged.world.PrimitiveLookup;
import com.xy.presence_footsteps_reforged.world.Solver;
import com.xy.presence_footsteps_reforged.world.StateLookup;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;

public class PFIsolator implements Isolator {
    private final Variator variator = new Variator();
    private final Index<Entity, Locomotion> locomotionMap = new LocomotionLookup();
    private final Lookup<Class<? extends Entity>> golemMap = new GolemLookup();
    private final Lookup<IBlockState> blockMap = new StateLookup();
    private final Lookup<SoundType> primitiveMap = new PrimitiveLookup();
    private final ImmediateSoundPlayer player;
    private final AcousticsPlayer acoustics;
    private final Solver solver = new PFSolver(this);

    public PFIsolator(SoundEngine engine) {
        this.player = new ImmediateSoundPlayer(engine);
        this.acoustics = new AcousticsPlayer(this.player);
    }

    @Override
    public AcousticLibrary getAcoustics() {
        return this.acoustics;
    }

    @Override
    public Solver getSolver() {
        return this.solver;
    }

    @Override
    public Index<Entity, Locomotion> getLocomotionMap() {
        return this.locomotionMap;
    }

    @Override
    public Lookup<Class<? extends Entity>> getGolemMap() {
        return this.golemMap;
    }

    @Override
    public Lookup<IBlockState> getBlockMap() {
        return this.blockMap;
    }

    @Override
    public Lookup<SoundType> getPrimitiveMap() {
        return this.primitiveMap;
    }

    @Override
    public SoundPlayer getSoundPlayer() {
        return this.player;
    }

    @Override
    public StepSoundPlayer getStepPlayer() {
        return this.player;
    }

    @Override
    public Variator getVariator() {
        return this.variator;
    }
}
