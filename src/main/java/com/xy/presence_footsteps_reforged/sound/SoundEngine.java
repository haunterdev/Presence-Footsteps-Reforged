package com.xy.presence_footsteps_reforged.sound;

import com.xy.presence_footsteps_reforged.PFConfig;
import com.xy.presence_footsteps_reforged.compat.DynamicSurroundingsCompat;
import com.xy.presence_footsteps_reforged.mixin.IMixinEntity;
import com.xy.presence_footsteps_reforged.sound.acoustics.AcousticsJsonParser;
import com.xy.presence_footsteps_reforged.sound.generator.Locomotion;
import com.xy.presence_footsteps_reforged.util.PlayerUtil;
import com.xy.presence_footsteps_reforged.util.ResourceUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class SoundEngine {
    private static final ResourceLocation BLOCK_MAP =
            new ResourceLocation("presencefootsteps", "config/blockmap.json");
    private static final ResourceLocation GOLEM_MAP =
            new ResourceLocation("presencefootsteps", "config/golemmap.json");
    private static final ResourceLocation LOCOMOTION_MAP =
            new ResourceLocation("presencefootsteps", "config/locomotionmap.json");
    private static final ResourceLocation PRIMITIVE_MAP =
            new ResourceLocation("presencefootsteps", "config/primitivemap.json");
    private static final ResourceLocation ACOUSTICS =
            new ResourceLocation("presencefootsteps", "config/acoustics.json");
    private static final ResourceLocation VARIATOR =
            new ResourceLocation("presencefootsteps", "config/variator.json");

    private PFIsolator isolator = new PFIsolator(this);
    private final PFConfig config;
    private DynamicSurroundingsCompat dsCompat;
    private boolean hasConfigurations;

    public SoundEngine(PFConfig config) {
        this.config = config;
    }

    public void setDsCompat(DynamicSurroundingsCompat dsCompat) {
        this.dsCompat = dsCompat;
    }

    public float getVolumeForSource(EntityLivingBase source) {
        float volume = (float) this.config.getGlobalVolume() / 100.0f;
        if (source instanceof EntityPlayer) {
            if (PlayerUtil.isClientPlayer(source)) {
                volume = volume * (float) this.config.getClientPlayerVolume() / 100.0f;
            } else {
                volume = volume * (float) this.config.getOtherPlayerVolume() / 100.0f;
            }
        }
        float runningProgress = ((StepSoundSource) source).getStepGenerator(this)
                .map(generator -> generator.getMotionTracker().getSpeedScalingRatio(source))
                .orElse(0.0f);
        return volume * (1.0f + (float) this.config.getRunningVolumeIncrease()
                / 100.0f * runningProgress);
    }

    public Isolator getIsolator() {
        return this.isolator;
    }

    public void reload() {
        if (this.config.getEnabled()) {
            this.reloadEverything(Minecraft.getMinecraft().getResourceManager());
        } else {
            this.shutdown();
        }
    }

    public boolean isRunning(Minecraft client) {
        return this.hasConfigurations && this.config.getEnabled()
                && this.dsCompat != null && this.dsCompat.shouldRunPF()
                && (client.isIntegratedServerRunning() || this.config.getEnabledMP());
    }

    private List<Entity> getTargets(Entity cameraEntity) {
        List<Entity> entities = cameraEntity.world.getEntitiesWithinAABBExcludingEntity(
                null,
                cameraEntity.getEntityBoundingBox().grow(16.0));
        List<Entity> filtered = new ArrayList<>();
        for (Entity e : entities) {
            if (!(e instanceof EntityLivingBase)) {
                continue;
            }
            if (e instanceof EntityWaterMob || e instanceof EntityFlying
                    || e instanceof EntityShulker || e instanceof EntityArmorStand
                    || e instanceof EntityBoat || e instanceof EntityMinecart) {
                continue;
            }
            if (this.isolator.getGolemMap().contains(e.getClass())) {
                continue;
            }
            if (e.isRiding()) {
                continue;
            }
            if (((EntityLivingBase) e).isPlayerSleeping()) {
                continue;
            }
            if (e instanceof EntityPlayer && ((EntityPlayer) e).isSpectator()) {
                continue;
            }
            if (e.getDistanceSq(cameraEntity) > 256.0) {
                continue;
            }
            if (!this.config.getEntitySelector().test(e)) {
                continue;
            }
            filtered.add(e);
        }
        if (filtered.size() < this.config.getMaxSteppingEntities()) {
            return filtered;
        }
        filtered.sort(Comparator.comparingDouble(e -> e.getDistanceSq(cameraEntity)));
        Set<Integer> alreadyVisited = new HashSet<>();
        List<Entity> result = new ArrayList<>();
        for (Entity e : filtered) {
            if (e == cameraEntity || e instanceof EntityPlayer
                    || alreadyVisited.size() < this.config.getMaxSteppingEntities()
                    && alreadyVisited.add(Objects.hash(e.getClass(), new BlockPos(e)))) {
                result.add(e);
            }
        }
        return result;
    }

    public void onFrame(Minecraft client, Entity cameraEntity) {
        if (client.isGamePaused() || !this.isRunning(client)) {
            return;
        }
        for (Entity e : this.getTargets(cameraEntity)) {
            try {
                ((StepSoundSource) e).getStepGenerator(this).ifPresent(generator -> {
                    generator.setIsolator(this.isolator);
                    if (generator.generateFootsteps((EntityLivingBase) e)) {
                        ((IMixinEntity) e).setNextStepDistance(Integer.MAX_VALUE);
                    } else if (((IMixinEntity) e).getNextStepDistance()
                            == Integer.MAX_VALUE) {
                        ((IMixinEntity) e).setNextStepDistance(
                                (int) e.distanceWalkedOnStepModified + 1);
                    }
                });
            } catch (Throwable t) {
                CrashReport report = CrashReport.makeCrashReport(t,
                        "Generating PF sounds for entity");
                CrashReportCategory section = report.makeCategory("Entity being ticked");
                if (e == null) {
                    section.addDetail("Entity Type", () -> "null");
                } else {
                    e.addEntityCrashInfo(section);
                    section.addDetail("Entity's Locomotion Type",
                            () -> String.valueOf(
                                    this.isolator.getLocomotionMap().lookup(e)));
                    section.addDetail("Entity is Golem",
                            () -> String.valueOf(
                                    this.isolator.getGolemMap()
                                            .contains(e.getClass())));
                }
                this.config.populateCrashReport(report.makeCategory("PF Configuration"));
                throw new net.minecraft.util.ReportedException(report);
            }
        }
        this.isolator.getSoundPlayer().think();
    }

    // DROPPED: onSoundRecieved and its packet mixin. The original compares a Holder with a SoundEvent, which is
    // never equal, so it lets every sound from the server through.

    public Locomotion getLocomotion(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            return Locomotion.forPlayer((EntityPlayer) entity,
                    Locomotion.byName(this.config.getLocomotion()));
        }
        return this.isolator.getLocomotionMap().lookup(entity);
    }

    public void reloadEverything(IResourceManager manager) {
        this.isolator = new PFIsolator(this);
        this.hasConfigurations = false;
        this.hasConfigurations = ResourceUtils.forEachReverse(BLOCK_MAP, manager,
                this.isolator.getBlockMap()::load);
        this.hasConfigurations |= ResourceUtils.forEach(GOLEM_MAP, manager,
                this.isolator.getGolemMap()::load);
        this.hasConfigurations |= ResourceUtils.forEach(PRIMITIVE_MAP, manager,
                this.isolator.getPrimitiveMap()::load);
        this.hasConfigurations |= ResourceUtils.forEach(LOCOMOTION_MAP, manager,
                this.isolator.getLocomotionMap()::load);
        this.hasConfigurations |= ResourceUtils.forEach(ACOUSTICS, manager,
                new AcousticsJsonParser(this.isolator.getAcoustics())::parse);
        this.hasConfigurations |= ResourceUtils.forEach(VARIATOR, manager,
                this.isolator.getVariator()::load);
    }

    public void shutdown() {
        this.isolator = new PFIsolator(this);
        this.hasConfigurations = false;
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player != null) {
            ((IMixinEntity) player).setNextStepDistance(0);
        }
    }
}
