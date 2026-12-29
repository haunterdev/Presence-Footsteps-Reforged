package com.xy.presence_footsteps_reforged.world;

import com.xy.presence_footsteps_reforged.sound.State;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;

public interface Solver {
    String MESSY_FOLIAGE_STRATEGY = "find_messy_foliage";

    boolean playAssociation(EntityLivingBase ply, Association assos, State eventType);

    Association findAssociation(EntityLivingBase ply, double verticalOffsetAsMinus, boolean isRightFoot);

    Association findAssociation(EntityLivingBase ply, BlockPos pos, String strategy);
}
