package com.xy.presence_footsteps_reforged.mixin;

import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLivingBase.class)
public interface IMixinEntityLivingBase {
    @Accessor("isJumping")
    boolean isJumping();
}
