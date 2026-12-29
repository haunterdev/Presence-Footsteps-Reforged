package com.xy.presence_footsteps_reforged.mixin;

import com.xy.presence_footsteps_reforged.sound.player.ImmediateSoundPlayer;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public abstract class MixinSoundManager {

    @Shadow
    private float getVolume(SoundCategory category) {
        throw new AssertionError();
    }

    @Inject(method = "getClampedVolume", at = @At("HEAD"), cancellable = true)
    private void onGetClampedVolume(ISound sound, CallbackInfoReturnable<Float> cir) {
        if (sound instanceof ImmediateSoundPlayer.UncappedSoundInstance) {
            ImmediateSoundPlayer.UncappedSoundInstance t =
                    (ImmediateSoundPlayer.UncappedSoundInstance) sound;
            cir.setReturnValue(MathHelper.clamp(
                    t.getVolume() * this.getVolume(t.getCategory()), 0.0f, t.getMaxVolume()));
        }
    }
}
