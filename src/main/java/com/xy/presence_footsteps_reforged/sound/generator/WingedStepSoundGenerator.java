package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.util.MathUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class WingedStepSoundGenerator extends TerrestrialStepSoundGenerator {
    protected boolean isFalling = false;
    protected FlightState state = FlightState.IDLE;
    protected int flapMod = 0;
    private long lastTimeImmobile;
    protected long nextFlapTime;

    public WingedStepSoundGenerator(Modifier<TerrestrialStepSoundGenerator> modifier) {
        super(modifier);
    }

    @Override
    public boolean generateFootsteps(EntityLivingBase ply) {
        this.lastTimeImmobile = this.timeImmobile;
        return super.generateFootsteps(ply);
    }

    @Override
    protected void simulateAirborne(EntityLivingBase ply) {
        this.isFalling = this.motionTracker.getMotionY() < -0.3;
        super.simulateAirborne(ply);
        if (this.isAirborne) {
            this.simulateFlying(ply);
        }
    }

    @Override
    protected boolean updateImmobileState(EntityLivingBase ply, float reference) {
        if (this.isAirborne) {
            boolean stationary = ply.motionX != 0.0 && ply.motionZ != 0.0;
            this.lastReference = reference;
            if (!this.isImmobile && stationary) {
                this.timeImmobile = System.currentTimeMillis();
                this.isImmobile = true;
            } else if (this.isImmobile && !stationary) {
                this.isImmobile = false;
                return System.currentTimeMillis() - this.timeImmobile
                        > (long) this.variator.IMMOBILE_DURATION;
            }
            return false;
        }
        return super.updateImmobileState(ply, reference);
    }

    protected int getWingSpeed() {
        switch (this.state) {
            case COASTING:
                if (this.flapMod == 0) {
                    return this.variator.WING_SPEED_COAST;
                }
                return this.variator.WING_SPEED_NORMAL * this.flapMod;
            case COASTING_STRAFING:
                return this.variator.WING_SPEED_NORMAL * (1 + this.flapMod);
            case DASHING:
                return this.variator.WING_SPEED_RAPID;
            case ASCENDING:
            case FLYING:
                return this.variator.WING_SPEED_NORMAL;
            default:
                return this.variator.WING_SPEED_IDLE;
        }
    }

    @Override
    protected void simulateJumpingLanding(EntityLivingBase ply) {
        if (this.hasStoppingConditions(ply)) {
            return;
        }
        long now = System.currentTimeMillis();
        float speed = (float) Math.sqrt(this.motionTracker.getHorizontalSpeed());
        if (this.isAirborne) {
            this.nextFlapTime = now + (long) this.variator.WING_JUMPING_REST_TIME;
        }
        boolean hugeLanding = !this.isAirborne
                && ply.fallDistance > this.variator.HUGEFALL_LANDING_DISTANCE_MIN;
        boolean speedingJumpStateChange = speed > this.variator.MIN_MOTION_HOR;
        if (hugeLanding || speedingJumpStateChange) {
            if (!this.isAirborne) {
                float volume = speedingJumpStateChange ? 2.0f
                        : MathUtil.scalex(ply.fallDistance,
                                this.variator.HUGEFALL_LANDING_DISTANCE_MIN,
                                this.variator.HUGEFALL_LANDING_DISTANCE_MAX);
                this.acoustics.playAcoustic(ply, "_SWIFT", State.LAND,
                        Options.singular("gliding_volume", volume));
            } else {
                this.acoustics.playAcoustic(ply, "_SWIFT", State.JUMP, Options.EMPTY);
            }
        }
        if (this.isAirborne && this.isJumping(ply)) {
            this.simulateJumping(ply);
        } else if (!this.isAirborne && hugeLanding) {
            this.simulateLanding(ply);
        }
    }

    protected void simulateFlying(EntityLivingBase ply) {
        long now = System.currentTimeMillis();
        if (this.updateState(this.motionTracker.getHorizontalSpeed(),
                this.motionTracker.getMotionY(), ply.moveStrafing)) {
            this.nextFlapTime = now + (long) this.variator.FLIGHT_TRANSITION_TIME;
        }
        if (!isUnderWater(ply) && !this.isFalling && now > this.nextFlapTime) {
            this.nextFlapTime = now + (long) this.getWingSpeed()
                    + (long) (ply.world.rand.nextInt(100) - 50);
            this.flapMod = (this.flapMod + 1) % (1 + ply.world.rand.nextInt(4));
            float volume = 1.0f;
            long diffImmobile = now - this.lastTimeImmobile;
            if (diffImmobile > (long) this.variator.WING_IMMOBILE_FADE_START) {
                volume -= MathUtil.scalex(diffImmobile,
                        this.variator.WING_IMMOBILE_FADE_START,
                        this.variator.WING_IMMOBILE_FADE_START
                                + this.variator.WING_IMMOBILE_FADE_DURATION);
            }
            this.acoustics.playAcoustic(ply, "_WING", State.WALK,
                    Options.singular("gliding_volume", volume));
        }
    }

    protected boolean updateState(double horSpeed, double verticalSpeed, double strafe) {
        float motionHor = (float) Math.sqrt(horSpeed);
        FlightState result = FlightState.IDLE;
        if (motionHor > this.variator.MIN_DASH_MOTION) {
            result = FlightState.DASHING;
        } else if (motionHor > this.variator.MIN_COAST_MOTION
                && (float) Math.abs(verticalSpeed) < this.variator.MIN_COAST_MOTION / 20.0f) {
            result = strafe > (double) this.variator.MIN_MOTION_Y
                    ? FlightState.COASTING_STRAFING : FlightState.COASTING;
        } else if (motionHor > this.variator.MIN_MOTION_HOR) {
            result = FlightState.FLYING;
        } else if (verticalSpeed < 0.0) {
            result = FlightState.DESCENDING;
        } else if ((float) verticalSpeed > this.variator.MIN_MOTION_Y) {
            result = FlightState.ASCENDING;
        }
        boolean changed = result != this.state;
        this.state = result;
        return changed;
    }

    private enum FlightState {
        DASHING,
        COASTING,
        COASTING_STRAFING,
        FLYING,
        IDLE,
        ASCENDING,
        DESCENDING
    }
}
