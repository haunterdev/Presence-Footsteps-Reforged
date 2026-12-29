package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.util.PlayerUtil;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;

public class MotionTracker {
    private double lastX;
    private double lastY;
    private double lastZ;
    protected double motionX;
    protected double motionY;
    protected double motionZ;
    private final TerrestrialStepSoundGenerator generator;

    public MotionTracker(TerrestrialStepSoundGenerator generator) {
        this.generator = generator;
    }

    public double getMotionX() {
        return this.motionX;
    }

    public double getMotionY() {
        return this.motionY;
    }

    public double getMotionZ() {
        return this.motionZ;
    }

    public double getHorizontalSpeed() {
        return this.motionX * this.motionX + this.motionZ * this.motionZ;
    }

    public boolean isStationary() {
        return this.motionX == 0.0 && this.motionZ == 0.0;
    }

    public void simulateMotionData(EntityLivingBase ply) {
        if (PlayerUtil.isClientPlayer(ply)) {
            this.motionX = ply.motionX;
            this.motionY = ply.motionY;
            this.motionZ = ply.motionZ;
        } else {
            this.motionX = ply.posX - this.lastX;
            this.lastX = ply.posX;
            this.motionY = ply.posY - this.lastY;
            if (ply.onGround) {
                this.motionY += 0.0784000015258789;
            }
            this.lastY = ply.posY;
            this.motionZ = ply.posZ - this.lastZ;
            this.lastZ = ply.posZ;
        }
        if (ply instanceof EntityOtherPlayerMP && ply.world.getTotalWorldTime() % 1L == 0L) {
            ply.distanceWalkedOnStepModified = this.motionX != 0.0 || this.motionZ != 0.0
                    ? (float)((double)ply.distanceWalkedOnStepModified
                        + Math.sqrt(Math.pow(this.motionX, 2.0) + Math.pow(this.motionY, 2.0)
                        + Math.pow(this.motionZ, 2.0)) * 0.8)
                    : (float)((double)ply.distanceWalkedOnStepModified
                        + Math.sqrt(Math.pow(this.motionX, 2.0) + Math.pow(this.motionZ, 2.0)) * 0.8);
            if (ply.onGround) {
                ply.fallDistance = 0.0f;
            } else if (this.motionY < 0.0) {
                ply.fallDistance = (float)((double)ply.fallDistance - this.motionY * 200.0);
            }
        }
    }

    public State pickState(EntityLivingBase ply, State walk, State run) {
        if (!PlayerUtil.isClientPlayer(ply)) {
            if (ply.isSprinting()) {
                return run;
            }
            return walk;
        }
        return this.getHorizontalSpeed() > (double)this.generator.variator.SPEED_TO_RUN ? run : walk;
    }

    public float getSpeedScalingRatio(EntityLivingBase entity) {
        this.generator.variator.RUNNING_RAMPUP_BEGIN = 0.011f;
        this.generator.variator.RUNNING_RAMPUP_END = 0.022f;
        double relativeSpeed = this.getHorizontalSpeed() + this.getMotionY() * this.getMotionY()
                - (double)this.generator.variator.RUNNING_RAMPUP_BEGIN;
        double maxSpeed = this.generator.variator.RUNNING_RAMPUP_END
                - this.generator.variator.RUNNING_RAMPUP_BEGIN;
        return (float)MathHelper.clamp(relativeSpeed / maxSpeed, 0.0, 1.0);
    }
}
