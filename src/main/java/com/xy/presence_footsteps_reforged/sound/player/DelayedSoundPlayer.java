package com.xy.presence_footsteps_reforged.sound.player;

import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.util.MathUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;

class DelayedSoundPlayer implements SoundPlayer {
    private static final float LATENESS_THRESHOLD = 1.5f;
    private static final double EARLYNESS_THRESHOLD_POW = 0.75;
    private static final long QUEUE_CLOSED = 86400000L;
    private final List<PendingSound> pending = new ArrayList<>();
    private final SoundPlayer immediate;
    private long nextPlayTime;
    private long currentTime;

    public DelayedSoundPlayer(SoundPlayer immediate) {
        this.immediate = immediate;
    }

    @Override
    public Random getRNG() {
        return this.immediate.getRNG();
    }

    @Override
    public void playSound(EntityLivingBase location, String soundName, float volume, float pitch, Options options) {
        // Once nextPlayTime lies out of reach nothing queued is ever played, so nothing is kept either
        if (this.nextPlayTime - System.currentTimeMillis() > QUEUE_CLOSED) {
            return;
        }
        this.pending.add(new PendingSound(location, soundName, volume, pitch, options));
    }

    @Override
    public void think() {
        this.currentTime = System.currentTimeMillis();
        if (this.pending.isEmpty() || this.currentTime < this.nextPlayTime) {
            return;
        }
        this.nextPlayTime = Long.MAX_VALUE;
        this.pending.removeIf(PendingSound::tick);
    }

    private class PendingSound {
        private final EntityLivingBase location;
        private final String soundName;
        private final float volume;
        private final float pitch;
        private final long timeToPlay;
        private final long maximum;

        public PendingSound(EntityLivingBase location, String soundName, float volume,
                            float pitch, Options options) {
            this.location = location;
            this.soundName = soundName;
            this.volume = volume;
            this.pitch = pitch;
            this.maximum = options.containsKey("skippable") ? -1L
                    : (long) options.get("delay_max");
            this.timeToPlay = System.currentTimeMillis()
                    + Math.max(MathUtil.randAB(DelayedSoundPlayer.this.getRNG(),
                            (long) options.get("delay_min"),
                            (long) options.get("delay_max")),
                    DelayedSoundPlayer.this.nextPlayTime);
        }

        public boolean tick() {
            switch (this.nextState(DelayedSoundPlayer.this.currentTime)) {
                case PLAYING:
                    DelayedSoundPlayer.this.immediate.playSound(
                            this.location, this.soundName,
                            this.volume, this.pitch, Options.EMPTY);
                    return false;
                case SKIPPING:
                    return true;
            }
            DelayedSoundPlayer.this.nextPlayTime = this.timeToPlay;
            return false;
        }

        private State nextState(long time) {
            if (time >= this.timeToPlay || (double) time >= (double) this.timeToPlay
                    - Math.pow(this.maximum, EARLYNESS_THRESHOLD_POW)) {
                if (time < this.timeToPlay) {
                    PresenceFootsteps.logger.debug("Playing early sound (early by "
                            + (this.timeToPlay - time) + "ms, tolerence is "
                            + Math.pow(this.maximum, EARLYNESS_THRESHOLD_POW));
                }
                long lateness = time - this.timeToPlay;
                if (this.maximum < 0L || (float) lateness <= (float) this.maximum / LATENESS_THRESHOLD) {
                    return State.PLAYING;
                }
                PresenceFootsteps.logger.debug("Skipped late sound (late by "
                        + lateness + "ms, tolerence is "
                        + (float) this.maximum / LATENESS_THRESHOLD + "ms)");
                return State.SKIPPING;
            }
            return State.PENDING;
        }
    }

    enum State {
        PENDING,
        PLAYING,
        SKIPPING
    }
}
