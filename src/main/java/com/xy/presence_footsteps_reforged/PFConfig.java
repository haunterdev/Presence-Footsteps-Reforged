package com.xy.presence_footsteps_reforged;

import com.xy.presence_footsteps_reforged.config.EntitySelector;
import net.minecraft.crash.CrashReportCategory;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class PFConfig {
    private final Configuration config;

    // Config values
    private boolean enabled = true;
    private int globalVolume = 70;
    private int clientPlayerVolume = 100;
    private int otherPlayerVolume = 100;
    private int runningVolumeIncrease = 0;
    private int wetSoundsVolume = 50;
    private boolean enabledMP = true;
    private int maxSteppingEntities = 50;
    private String locomotion = "NONE";
    private String footstepAuthority = "PRESENCE_FILL_GAPS";
    private String entitySelector = "ALL";

    private static final String CATEGORY_GENERAL = "general";
    private static final String CATEGORY_VOLUME = "volume";
    private static final String CATEGORY_ADVANCED = "advanced";

    public PFConfig(File configFile) {
        this.config = new Configuration(configFile);
        load();
    }

    public void load() {
        config.load();

        enabled = config.getBoolean("enabled", CATEGORY_GENERAL, true,
                "Enable Presence Footsteps");

        footstepAuthority = config.getString("footstepAuthority", CATEGORY_GENERAL,
                "PRESENCE_FILL_GAPS",
                "Which mod controls footsteps: PRESENCE_ONLY, DYNAMIC_SURROUNDINGS_ONLY, or PRESENCE_FILL_GAPS",
                new String[]{"PRESENCE_ONLY", "DYNAMIC_SURROUNDINGS_ONLY", "PRESENCE_FILL_GAPS"});

        globalVolume = config.getInt("globalVolume", CATEGORY_VOLUME, 70, 0, 100,
                "Global volume percentage");

        clientPlayerVolume = config.getInt("clientPlayerVolume", CATEGORY_VOLUME, 100, 0, 100,
                "Volume percentage for the client player's own footsteps");

        otherPlayerVolume = config.getInt("otherPlayerVolume", CATEGORY_VOLUME, 100, 0, 100,
                "Volume percentage for other players' footsteps");

        runningVolumeIncrease = config.getInt("runningVolumeIncrease", CATEGORY_VOLUME, 0, -100, 100,
                "Volume percentage added when running");

        enabledMP = config.getBoolean("enabledMP", CATEGORY_ADVANCED, true,
                "Enable footstep sounds in multiplayer");

        maxSteppingEntities = config.getInt("maxSteppingEntities", CATEGORY_ADVANCED, 50, 1, Integer.MAX_VALUE,
                "Maximum number of entities that make footsteps at once");

        locomotion = config.getString("locomotion", CATEGORY_ADVANCED, "NONE",
                "Player locomotion type: NONE (auto), BIPED, QUADRUPED, FLYING, or FLYING_BIPED",
                new String[]{"NONE", "BIPED", "QUADRUPED", "FLYING", "FLYING_BIPED"});

        entitySelector = config.getString("entitySelector", CATEGORY_ADVANCED, "ALL",
                "Which entities to generate footsteps for: ALL, PLAYERS_AND_HOSTILES, PLAYERS_ONLY",
                new String[]{"ALL", "PLAYERS_AND_HOSTILES", "PLAYERS_ONLY"});

        wetSoundsVolume = config.getInt("wetSoundsVolume", CATEGORY_VOLUME, 50, 0, 100,
                "Volume percentage for wet footstep sounds");

        if (config.hasChanged()) {
            config.save();
        }
    }

    public boolean getEnabled() { return enabled && globalVolume > 0; }
    public int getGlobalVolume() { return globalVolume; }
    public int getClientPlayerVolume() { return clientPlayerVolume; }
    public int getOtherPlayerVolume() { return otherPlayerVolume; }
    public int getRunningVolumeIncrease() { return runningVolumeIncrease; }
    public boolean getEnabledMP() { return enabledMP && getEnabled(); }
    public int getMaxSteppingEntities() { return maxSteppingEntities; }
    public String getLocomotion() { return locomotion; }
    public String getFootstepAuthority() { return footstepAuthority; }
    public int getWetSoundsVolume() { return wetSoundsVolume; }

    public EntitySelector getEntitySelector() {
        try {
            return EntitySelector.valueOf(entitySelector.toUpperCase());
        } catch (IllegalArgumentException e) {
            return EntitySelector.ALL;
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        config.get(CATEGORY_GENERAL, "enabled", true).set(enabled);
        config.save();
    }

    public void populateCrashReport(CrashReportCategory category) {
        category.addDetail("PF Enabled", () -> String.valueOf(enabled));
        category.addDetail("PF Global Volume", () -> String.valueOf(globalVolume));
        category.addDetail("PF Footstep Authority", () -> footstepAuthority);
        category.addDetail("PF Locomotion", () -> locomotion);
        category.addDetail("PF Max Stepping Entities", () -> String.valueOf(maxSteppingEntities));
    }
}
