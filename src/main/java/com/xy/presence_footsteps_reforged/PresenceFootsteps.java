package com.xy.presence_footsteps_reforged;

import com.xy.presence_footsteps_reforged.compat.DynamicSurroundingsCompat;
import com.xy.presence_footsteps_reforged.sound.SoundEngine;
import com.xy.presence_footsteps_reforged.util.BlockReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = PresenceFootsteps.MOD_ID,
    name = "Presence Footsteps Reforged",
    version = PresenceFootsteps.VERSION,
    clientSideOnly = true,
    acceptableRemoteVersions = "*",
    acceptedMinecraftVersions = "[1.12.2]",
    dependencies = "required-after:mixinbooter@[8.0,)"
)
public class PresenceFootsteps {
    public static final String MOD_ID = "presence_footsteps_reforged";
    public static final String VERSION = "1.0.1";
    public static final Logger logger = LogManager.getLogger("PresenceFootsteps");

    private static PresenceFootsteps instance;
    public SoundEngine engine;
    public PFConfig config;
    public PFDebugHud debugHud;
    public DynamicSurroundingsCompat dsCompat;
    public boolean isDangerous = false;

    public PresenceFootsteps() {
        instance = this;
    }

    public static PresenceFootsteps getInstance() {
        return instance;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new PFConfig(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void init(FMLInitializationEvent event) {
        engine = new SoundEngine(config);
        debugHud = new PFDebugHud();
        dsCompat = new DynamicSurroundingsCompat(config);
        engine.setDsCompat(dsCompat);

        // Register resource reload listener
        IResourceManager resManager = Minecraft.getMinecraft().getResourceManager();
        if (resManager instanceof IReloadableResourceManager) {
            ((IReloadableResourceManager) resManager)
                    .registerReloadListener(new IResourceManagerReloadListener() {
                        @Override
                        public void onResourceManagerReload(IResourceManager resourceManager) {
                            engine.reload();
                        }
                    });
        }

        // Initial load
        engine.reload();

        // Register tick handler for onFrame processing
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(debugHud);

        // DROPPED: key.presencefootsteps.settings. The original puts the key on the controls list, and nothing reads it.

        // Register commands
        ClientCommandHandler.instance.registerCommand(new PFDebugHud.PFCommand());
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        Entity cameraEntity = mc.getRenderViewEntity();
        if (mc.world != null && cameraEntity != null && !cameraEntity.isDead) {
            engine.onFrame(mc, cameraEntity);
        }
    }
}
