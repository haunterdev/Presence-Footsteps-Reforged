package com.xy.presence_footsteps_reforged.sound.generator;

import com.xy.presence_footsteps_reforged.util.PlayerUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public enum Locomotion {
    NONE,
    BIPED(() -> new TerrestrialStepSoundGenerator(new Modifier<TerrestrialStepSoundGenerator>())),
    QUADRUPED(() -> new TerrestrialStepSoundGenerator(new QuadrupedModifier())),
    FLYING(() -> new WingedStepSoundGenerator(new QuadrupedModifier())),
    FLYING_BIPED(() -> new WingedStepSoundGenerator(new Modifier<TerrestrialStepSoundGenerator>()));

    private static final Map<String, Locomotion> REGISTRY = new HashMap<>();
    private static final String AUTO_TRANSLATION_KEY = "menu.pf.stance.auto";
    private final String translationKey = "menu.pf.stance." + this.name().toLowerCase();
    private final Supplier<Optional<StepSoundGenerator>> constructor;

    Locomotion() {
        this.constructor = Optional::empty;
    }

    Locomotion(Supplier<StepSoundGenerator> gen) {
        this.constructor = () -> Optional.of(gen.get());
    }

    public Optional<StepSoundGenerator> supplyGenerator() {
        return this.constructor.get();
    }

    public String getTranslationKey() {
        return this == NONE ? AUTO_TRANSLATION_KEY : this.translationKey;
    }

    public String getDisplayName() {
        return net.minecraft.client.resources.I18n.format("pf.stance",
                net.minecraft.client.resources.I18n.format(this.translationKey));
    }

    public static Locomotion byName(String name) {
        return REGISTRY.getOrDefault(name.toUpperCase(), BIPED);
    }

    public static Locomotion forLiving(Entity entity, Locomotion fallback) {
        if (MineLP.hasPonies()) {
            return MineLP.getLocomotion(entity, fallback);
        }
        return fallback;
    }

    public static Locomotion forPlayer(EntityPlayer ply, Locomotion preference) {
        if (preference == NONE) {
            if (PlayerUtil.isClientPlayer(ply) && MineLP.hasPonies()) {
                return MineLP.getLocomotion(ply);
            }
            return BIPED;
        }
        return preference;
    }

    static {
        for (Locomotion i : Locomotion.values()) {
            REGISTRY.put(i.name(), i);
            REGISTRY.put(String.valueOf(i.ordinal()), i);
        }
    }
}
