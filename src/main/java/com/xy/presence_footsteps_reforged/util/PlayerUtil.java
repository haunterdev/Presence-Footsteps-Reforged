package com.xy.presence_footsteps_reforged.util;

import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PlayerUtil {
    private static final Map<Class<?>, Float> DEFAULT_WIDTHS = new HashMap<>();
    public static boolean isClientPlayer(Entity entity) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return false;
        return entity instanceof EntityPlayer
                && !(entity instanceof EntityOtherPlayerMP)
                && (mc.player == entity
                    || mc.player.getUniqueID().equals(entity.getUniqueID()));
    }

    public static float getScale(EntityLivingBase entity) {
        return MathHelper.clamp(entity.width / getDefaultWidth(entity), 0.01f, 200.0f);
    }

    /** The width a mob of this kind has by default, before growing up or slime size change it. */
    private static float getDefaultWidth(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            return 0.6f;
        }
        return DEFAULT_WIDTHS.computeIfAbsent(entity.getClass(), type -> {
            if (entity instanceof EntitySlime) {
                return 2.04f;
            }
            EntityEntry entry = EntityRegistry.getEntry(entity.getClass());
            if (entry != null) {
                try {
                    float width = entry.newInstance(entity.world).width;
                    if (width > 0.0f) {
                        return width;
                    }
                } catch (Throwable t) {
                    PresenceFootsteps.logger.debug("No default size for " + entry.getRegistryName(), t);
                }
            }
            return entity.width > 0.0f ? entity.width : 0.6f;
        });
    }
}
