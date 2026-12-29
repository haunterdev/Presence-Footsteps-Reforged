package com.xy.presence_footsteps_reforged.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface IMixinEntity {
    @Accessor("nextStepDistance")
    void setNextStepDistance(int value);

    @Accessor("nextStepDistance")
    int getNextStepDistance();
}
