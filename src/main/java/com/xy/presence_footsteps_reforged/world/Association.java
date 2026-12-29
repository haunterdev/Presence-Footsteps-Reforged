package com.xy.presence_footsteps_reforged.world;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

public final class Association {
    public static final Association NOT_EMITTER = new Association();

    private final IBlockState blockState;
    private final BlockPos pos;
    private String data = "NOT_EMITTER";
    private String wetData = "NOT_EMITTER";
    private EntityLivingBase source;

    public Association() {
        this(Blocks.AIR.getDefaultState(), BlockPos.ORIGIN);
    }

    public Association(IBlockState state, BlockPos pos) {
        this.blockState = state;
        this.pos = pos;
    }

    public Association at(EntityLivingBase source) {
        if (!this.isNull()) {
            this.source = source;
        }
        return this;
    }

    public Association withDry(@Nullable String data) {
        if (!this.isNull() && data != null) {
            this.data = data;
        }
        return this;
    }

    public Association withWet(@Nullable String data) {
        if (!this.isNull() && data != null) {
            this.wetData = data;
        }
        return this;
    }

    public boolean isNull() {
        return this == NOT_EMITTER;
    }

    public boolean isNotEmitter() {
        return this.isNull() || (Emitter.isNonEmitter(this.data) && Emitter.isNonEmitter(this.wetData));
    }

    public boolean hasAssociation() {
        return !this.isNotEmitter() && this.isResult();
    }

    public boolean isResult() {
        return Emitter.isResult(this.data) || Emitter.isResult(this.wetData);
    }

    public String getAcousticName() {
        return this.data;
    }

    public String getWetAcousticName() {
        return this.wetData;
    }

    public EntityLivingBase getSource() {
        return this.source;
    }

    public IBlockState getState() {
        return this.blockState;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public SoundType getSoundGroup() {
        return this.blockState.getBlock().getSoundType(this.blockState,
                this.source == null ? null : this.source.world, this.pos, this.source);
    }

    public boolean dataEquals(Association other) {
        return this.hasAssociation() && Objects.equals(this.data, other.data);
    }
}
