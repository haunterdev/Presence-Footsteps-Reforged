package com.xy.presence_footsteps_reforged.sound.player;

import com.xy.presence_footsteps_reforged.sound.Options;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;

public interface SoundPlayer {
    void playSound(EntityLivingBase location, String soundName, float volume, float pitch, Options options);

    Random getRNG();

    void think();
}
