package com.xy.presence_footsteps_reforged.sound.acoustics;

import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.sound.player.SoundPlayer;
import net.minecraft.entity.EntityLivingBase;

public interface Acoustic {
    void playSound(SoundPlayer player, EntityLivingBase location, State event, Options inputOptions);
}
