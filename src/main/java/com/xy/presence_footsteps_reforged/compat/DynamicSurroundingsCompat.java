package com.xy.presence_footsteps_reforged.compat;

import com.xy.presence_footsteps_reforged.PFConfig;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class DynamicSurroundingsCompat {
    private final PFConfig config;
    private final boolean dsPresent;

    public DynamicSurroundingsCompat(PFConfig config) {
        this.config = config;
        this.dsPresent = checkDSPresent();
    }

    private boolean checkDSPresent() {
        try {
            Class.forName("org.orecruncher.dsurround.ModOptions",
                    false, getClass().getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public boolean shouldRunPF() {
        if (!this.dsPresent) {
            return true;
        }
        String authority = this.config.getFootstepAuthority();
        if ("DYNAMIC_SURROUNDINGS_ONLY".equals(authority)) {
            return false;
        }
        // PRESENCE_ONLY and PRESENCE_FILL_GAPS both allow PF to run
        return true;
    }

    public boolean isDSPresent() {
        return this.dsPresent;
    }
}
