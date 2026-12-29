package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.config.Variator;
import com.xy.presence_footsteps_reforged.mixin.IMixinEntityLivingBase;
import com.xy.presence_footsteps_reforged.sound.Isolator;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.acoustics.AcousticLibrary;
import com.xy.presence_footsteps_reforged.util.PlayerUtil;
import com.xy.presence_footsteps_reforged.world.Association;
import com.xy.presence_footsteps_reforged.world.Solver;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class TerrestrialStepSoundGenerator implements StepSoundGenerator {
    protected Solver solver;
    protected AcousticLibrary acoustics;
    protected Variator variator;
    protected final MotionTracker motionTracker = new MotionTracker(this);
    protected float dmwBase;
    protected float dwmYChange;
    protected double yPosition;
    protected boolean isAirborne;
    protected float lastReference;
    protected boolean isImmobile;
    protected long timeImmobile;
    protected long immobilePlayback;
    protected int immobileInterval;
    protected boolean isRightFoot;
    protected double xMovec;
    protected double zMovec;
    protected boolean scalStat;
    private boolean stepThisFrame;
    private boolean isMessyFoliage;
    private long brushesTime;
    private final Modifier<TerrestrialStepSoundGenerator> modifier;
    private boolean playedSound;
    private int ticksInactive;

    public TerrestrialStepSoundGenerator(Modifier<TerrestrialStepSoundGenerator> modifier) {
        this.modifier = modifier;
    }

    @Override
    public boolean isInactive() {
        return this.ticksInactive > 23;
    }

    @Override
    public void setIsolator(Isolator isolator) {
        this.solver = isolator.getSolver();
        this.acoustics = isolator.getAcoustics();
        this.variator = isolator.getVariator();
    }

    @Override
    public MotionTracker getMotionTracker() {
        return this.motionTracker;
    }

    @Override
    public boolean generateFootsteps(EntityLivingBase ply) {
        this.motionTracker.simulateMotionData(ply);
        this.playedSound = this.motionTracker.isStationary();
        this.simulateFootsteps(ply);
        this.simulateAirborne(ply);
        this.simulateBrushes(ply);
        this.simulateStationary(ply);
        this.ticksInactive = !this.playedSound ? ++this.ticksInactive : 0;
        return !this.isInactive();
    }

    protected void simulateStationary(EntityLivingBase ply) {
        if (this.isImmobile && (ply.onGround || !isUnderWater(ply)) && this.playbackImmobile()) {
            Association assos = this.solver.findAssociation(ply, 0.0, this.isRightFoot);
            if (assos.hasAssociation() || !this.isImmobile) {
                this.playedSound |= this.solver.playAssociation(ply, assos, State.STAND);
            }
        }
    }

    protected boolean playbackImmobile() {
        long now = System.currentTimeMillis();
        if (now - this.immobilePlayback > (long) this.immobileInterval) {
            this.immobilePlayback = now;
            this.immobileInterval = (int) Math.floor(Math.random()
                    * (double) (this.variator.IMOBILE_INTERVAL_MAX
                    - this.variator.IMOBILE_INTERVAL_MIN)
                    + (double) this.variator.IMOBILE_INTERVAL_MIN);
            return true;
        }
        return false;
    }

    protected boolean updateImmobileState(EntityLivingBase ply, float reference) {
        float diff = this.lastReference - reference;
        this.lastReference = reference;
        if (!this.isImmobile && diff == 0.0f) {
            this.timeImmobile = System.currentTimeMillis();
            this.isImmobile = true;
        } else if (this.isImmobile && diff != 0.0f) {
            this.isImmobile = false;
            return System.currentTimeMillis() - this.timeImmobile
                    > (long) this.variator.IMMOBILE_DURATION;
        }
        return false;
    }

    protected void simulateFootsteps(EntityLivingBase ply) {
        float distanceReference = ply.distanceWalkedOnStepModified;
        this.stepThisFrame = false;
        if (this.dmwBase > distanceReference) {
            this.dmwBase = 0.0f;
            this.dwmYChange = 0.0f;
        }
        double movX = this.motionTracker.getMotionX();
        double movZ = this.motionTracker.getMotionZ();
        double scal = movX * this.xMovec + movZ * this.zMovec;
        if (this.scalStat != (scal < (double) 0.001f)) {
            this.scalStat = !this.scalStat;
            if (this.scalStat && this.variator.PLAY_WANDER && !this.hasStoppingConditions(ply)) {
                this.playedSound |= this.solver.playAssociation(ply,
                        this.solver.findAssociation(ply, 0.0, this.isRightFoot),
                        State.WANDER);
            }
        }
        this.xMovec = movX;
        this.zMovec = movZ;
        float dwm = distanceReference - this.dmwBase;
        boolean immobile = this.updateImmobileState(ply, distanceReference);
        if (immobile && !ply.isOnLadder()) {
            dwm = 0.0f;
            this.dmwBase = distanceReference;
        }
        if (ply.onGround || isUnderWater(ply) || ply.isOnLadder()) {
            State event = null;
            float distance = 0.0f;
            double verticalOffsetAsMinus = 0.0;
            if (ply.isOnLadder() && !ply.onGround) {
                distance = this.variator.DISTANCE_LADDER;
            } else if (!isUnderWater(ply)
                    && Math.abs(this.yPosition - ply.posY) > 0.4) {
                if (this.yPosition < ply.posY) {
                    distance = this.variator.DISTANCE_STAIR;
                    event = this.motionTracker.pickState(ply, State.UP, State.UP_RUN);
                } else if (!ply.isSneaking()) {
                    distance = -1.0f;
                    verticalOffsetAsMinus = 0.0;
                    event = this.motionTracker.pickState(ply, State.DOWN, State.DOWN_RUN);
                }
                this.dwmYChange = distanceReference;
            } else {
                distance = this.variator.DISTANCE_HUMAN;
            }
            if (event == null) {
                event = this.motionTracker.pickState(ply, State.WALK, State.RUN);
            }
            distance = this.modifier.reevaluateDistance(event, distance);
            distance *= (PlayerUtil.getScale(ply) - 1.0f) * 0.6f + 1.0f;
            if (dwm > distance) {
                this.produceStep(ply, event, verticalOffsetAsMinus);
                this.modifier.stepped(this, ply, event);
                this.dmwBase = distanceReference;
            }
        }
        if (ply.onGround) {
            this.yPosition = ply.posY;
        }
    }

    public final void produceStep(EntityLivingBase ply, @Nullable State event) {
        this.produceStep(ply, event, 0.0);
    }

    public final void produceStep(EntityLivingBase ply, @Nullable State event,
                                  double verticalOffsetAsMinus) {
        if (event == null) {
            event = this.motionTracker.pickState(ply, State.WALK, State.RUN);
        }
        if (this.hasStoppingConditions(ply)) {
            float speed = (float) Math.sqrt(
                    ply.motionX * ply.motionX + ply.motionY * ply.motionY
                    + ply.motionZ * ply.motionZ);
            float volume = Math.min(1.0f, speed * 0.35f);
            State state = isUnderWater(ply) ? State.SWIM : event;
            this.acoustics.playAcoustic(ply, "_SWIM", state,
                    Options.singular("gliding_volume", volume));
            this.playedSound |= this.solver.playAssociation(ply,
                    this.solver.findAssociation(ply,
                            new BlockPos(ply).down(), "find_messy_foliage"),
                    event);
        } else {
            if (!ply.isSneaking() || event.isExtraLoud()) {
                this.playedSound |= this.solver.playAssociation(ply,
                        this.solver.findAssociation(ply, verticalOffsetAsMinus,
                                this.isRightFoot),
                        event);
            }
            this.isRightFoot = !this.isRightFoot;
        }
        this.stepThisFrame = true;
    }

    protected static boolean isUnderWater(Entity ply) {
        return ply.isInWater() && ply.isInsideOfMaterial(Material.WATER);
    }

    protected boolean hasStoppingConditions(Entity ply) {
        return ply.isInWater();
    }

    protected void simulateAirborne(EntityLivingBase ply) {
        if ((ply.onGround || ply.isOnLadder()) == this.isAirborne) {
            this.isAirborne = !this.isAirborne;
            this.simulateJumpingLanding(ply);
        }
    }

    protected boolean isJumping(EntityLivingBase ply) {
        return ((IMixinEntityLivingBase) ply).isJumping();
    }

    protected double getOffsetMinus(EntityLivingBase ply) {
        if (ply instanceof EntityOtherPlayerMP) {
            return 1.0;
        }
        return 0.0;
    }

    protected void simulateJumpingLanding(EntityLivingBase ply) {
        if (this.hasStoppingConditions(ply)) {
            return;
        }
        if (this.isAirborne && this.isJumping(ply)) {
            this.simulateJumping(ply);
        } else if (!this.isAirborne) {
            this.simulateLanding(ply);
        }
    }

    protected void simulateJumping(EntityLivingBase ply) {
        if (this.variator.EVENT_ON_JUMP) {
            if (this.motionTracker.getHorizontalSpeed()
                    < (double) this.variator.SPEED_TO_JUMP_AS_MULTIFOOT) {
                this.playMultifoot(ply, this.getOffsetMinus(ply) + 0.4, State.WANDER);
            } else {
                this.playSinglefoot(ply, this.getOffsetMinus(ply) + 0.4,
                        State.JUMP, this.isRightFoot);
            }
        }
    }

    protected void simulateLanding(EntityLivingBase ply) {
        if (ply.fallDistance > 0.0f) {
            if (ply.fallDistance > this.variator.LAND_HARD_DISTANCE_MIN) {
                this.playMultifoot(ply, this.getOffsetMinus(ply), State.LAND);
            } else if (!ply.isSneaking()) {
                this.playSinglefoot(ply, this.getOffsetMinus(ply),
                        this.motionTracker.pickState(ply, State.CLIMB, State.CLIMB_RUN),
                        this.isRightFoot);
                if (!this.stepThisFrame) {
                    this.isRightFoot = !this.isRightFoot;
                }
            }
        }
    }

    private void simulateBrushes(EntityLivingBase ply) {
        if (this.brushesTime > System.currentTimeMillis()) {
            return;
        }
        this.brushesTime = System.currentTimeMillis() + 100L;
        if (this.motionTracker.isStationary() || ply.isSneaking()) {
            return;
        }
        double ridingOffset = ply.isRiding() ? ply.getYOffset() : 0.0;
        double groundOffset = ply.onGround ? 0.0 : 0.25;
        BlockPos brushPos = new BlockPos(ply.posX,
                ply.posY - 0.1 - ridingOffset - groundOffset,
                ply.posZ);
        Association assos = this.solver.findAssociation(ply, brushPos, "find_messy_foliage");
        if (!assos.isNull()) {
            if (!this.isMessyFoliage) {
                this.isMessyFoliage = true;
                this.playedSound |= this.solver.playAssociation(ply, assos, State.WALK);
            }
        } else if (this.isMessyFoliage) {
            this.isMessyFoliage = false;
        }
    }

    protected void playSinglefoot(EntityLivingBase ply, double verticalOffsetAsMinus,
                                  State eventType, boolean foot) {
        Association assos = this.solver.findAssociation(ply, verticalOffsetAsMinus, this.isRightFoot);
        if (assos.isNotEmitter()) {
            assos = this.solver.findAssociation(ply, verticalOffsetAsMinus + 1.0, this.isRightFoot);
        }
        this.playedSound |= this.solver.playAssociation(ply, assos, eventType);
    }

    protected void playMultifoot(EntityLivingBase ply, double verticalOffsetAsMinus,
                                 State eventType) {
        Association leftFoot = this.solver.findAssociation(ply, verticalOffsetAsMinus, false);
        Association rightFoot = this.solver.findAssociation(ply, verticalOffsetAsMinus, true);
        if (leftFoot.dataEquals(rightFoot)) {
            if (this.isRightFoot) {
                leftFoot = Association.NOT_EMITTER;
            } else {
                rightFoot = Association.NOT_EMITTER;
            }
        }
        this.playedSound |= this.solver.playAssociation(ply, leftFoot, eventType);
        this.playedSound |= this.solver.playAssociation(ply, rightFoot, eventType);
    }
}
