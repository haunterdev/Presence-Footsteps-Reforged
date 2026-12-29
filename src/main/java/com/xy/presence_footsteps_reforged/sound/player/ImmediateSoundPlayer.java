package com.xy.presence_footsteps_reforged.sound.player;

import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.SoundEngine;
import com.xy.presence_footsteps_reforged.util.PlayerUtil;
import com.xy.presence_footsteps_reforged.world.Association;
import java.util.Random;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ImmediateSoundPlayer implements SoundPlayer, StepSoundPlayer {
    private final Random random = new Random();
    private final DelayedSoundPlayer delayedPlayer = new DelayedSoundPlayer(this);
    private final SoundEngine engine;

    public ImmediateSoundPlayer(SoundEngine engine) {
        this.engine = engine;
    }

    @Override
    public Random getRNG() {
        return this.random;
    }

    @Override
    public void playStep(Association assos) {
        SoundType soundType = assos.getSoundGroup();
        IBlockState state = assos.getState();
        if (!state.getMaterial().isLiquid() && soundType != null) {
            IBlockState beside = assos.getSource().world.getBlockState(assos.getPos().up());
            if (beside.getBlock() == Blocks.SNOW_LAYER) {
                soundType = Blocks.SNOW_LAYER.getSoundType(beside, assos.getSource().world,
                        assos.getPos().up(), assos.getSource());
            }
            this.playAttenuatedSound(assos.getSource(),
                    soundType.getStepSound().getSoundName().toString(),
                    soundType.getVolume() * 0.15f,
                    soundType.getPitch());
        }
    }

    @Override
    public void playSound(EntityLivingBase location, String soundName, float volume,
                          float pitch, Options options) {
        if (options.containsKey("delay_min") && options.containsKey("delay_max")) {
            this.delayedPlayer.playSound(location, soundName, volume, pitch, options);
            return;
        }
        this.playAttenuatedSound(location, soundName,
                volume *= options.getOrDefault("volume_percentage", 1.0f), pitch);
    }

    private void playAttenuatedSound(EntityLivingBase location, String soundName,
                                     float volume, float pitch) {
        Minecraft mc = Minecraft.getMinecraft();
        double distance = ActiveRenderInfo.projectViewFromEntity(mc.getRenderViewEntity(), 1.0)
                .squareDistanceTo(location.getPositionVector());
        volume *= this.engine.getVolumeForSource(location);
        pitch /= (PlayerUtil.getScale(location) - 1.0f) * 0.6f + 1.0f;
        UncappedSoundInstance sound = new UncappedSoundInstance(soundName, volume, pitch, location);
        if (distance > 100.0) {
            mc.getSoundHandler().playDelayedSound(sound,
                    (int) Math.floor(Math.sqrt(distance) / 2.0));
        } else {
            mc.getSoundHandler().playSound(sound);
        }
    }

    @Override
    public void think() {
        this.delayedPlayer.think();
    }

    @SideOnly(Side.CLIENT)
    public static class UncappedSoundInstance extends PositionedSoundRecord {
        public UncappedSoundInstance(String soundName, float volume, float pitch, Entity entity) {
            super(getSoundId(soundName, entity),
                    entity.getSoundCategory(),
                    volume, pitch, false, 0,
                    ISound.AttenuationType.LINEAR,
                    (float) entity.posX, (float) entity.posY, (float) entity.posZ);
        }

        public float getMaxVolume() {
            return 3.0f;
        }

        private static ResourceLocation getSoundId(String name, Entity location) {
            if (name.indexOf(':') >= 0) {
                return new ResourceLocation(name);
            }
            String domain = "presencefootsteps";
            if (!PlayerUtil.isClientPlayer(location)) {
                domain = domain + "mono";
            }
            return new ResourceLocation(domain, name);
        }
    }
}
