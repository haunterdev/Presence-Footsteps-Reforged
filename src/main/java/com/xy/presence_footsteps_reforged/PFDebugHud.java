package com.xy.presence_footsteps_reforged;

import com.xy.presence_footsteps_reforged.sound.Isolator;
import com.xy.presence_footsteps_reforged.util.BlockReport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PFDebugHud {
    private boolean enabled = false;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!this.enabled) return;
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fr = mc.fontRenderer;
        List<String> list = new ArrayList<>();
        list.add("PF Engine: " + (PresenceFootsteps.getInstance().engine.isRunning(mc) ? "running" : "stopped"));
        if (mc.world != null) {
            this.render(mc, list);
        }
        int y = 2;
        for (String line : list) {
            fr.drawStringWithShadow(line, 2, y, 0xFFFFFF);
            y += fr.FONT_HEIGHT;
        }
    }

    private void render(Minecraft mc, List<String> list) {
        Isolator isolator = PresenceFootsteps.getInstance().engine.getIsolator();
        RayTraceResult hit = mc.objectMouseOver;
        if (hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            IBlockState state = mc.world.getBlockState(pos).getActualState(mc.world, pos);
            SoundType sound = state.getBlock().getSoundType(state, mc.world, pos, mc.player);
            renderSoundList("Primitive: " + sound.getStepSound().getSoundName() + "@"
                    + String.format(Locale.ENGLISH, "%.2f_%.2f", sound.getVolume(), sound.getPitch()),
                    isolator.getPrimitiveMap().getAssociations(sound), list);
            renderSoundList("PF Sounds", isolator.getBlockMap().getAssociations(state), list);
        }
        if (mc.pointedEntity != null) {
            renderSoundList("PF Golem Sounds",
                    isolator.getGolemMap().getAssociations(mc.pointedEntity.getClass()), list);
            list.add(isolator.getLocomotionMap().lookup(mc.pointedEntity).getDisplayName());
        }
    }

    private static void renderSoundList(String title, Map<String, String> sounds, List<String> list) {
        list.add("");
        list.add(title);
        if (sounds.isEmpty()) {
            list.add("UNASSIGNED");
        } else {
            sounds.forEach((key, value) -> list.add((key.isEmpty() ? "default" : key) + ": " + value));
        }
    }

    @SideOnly(Side.CLIENT)
    public static class PFCommand extends CommandBase {
        @Override
        public String getName() {
            return "pf";
        }

        @Override
        public String getUsage(ICommandSender sender) {
            return "/pf <report|toggle|reload>";
        }

        @Override
        public void execute(MinecraftServer server, ICommandSender sender, String[] args)
                throws CommandException {
            if (args.length == 0) {
                say(sender, "Usage: " + getUsage(sender));
                return;
            }
            PresenceFootsteps pf = PresenceFootsteps.getInstance();
            switch (args[0]) {
                case "report":
                    new BlockReport("pf_report").execute(null);
                    break;
                case "toggle":
                    pf.debugHud.setEnabled(!pf.debugHud.isEnabled());
                    say(sender, "Debug HUD " + (pf.debugHud.isEnabled() ? "enabled" : "disabled"));
                    break;
                case "reload":
                    pf.engine.reload();
                    say(sender, "PF config reloaded");
                    break;
                default:
                    say(sender, "Unknown subcommand: " + args[0]);
            }
        }

        /** Answers in the player's own chat; a client command has no server to notify. */
        private static void say(ICommandSender sender, String text) {
            sender.sendMessage(new TextComponentString(text));
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;
        }

        @Override
        public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender,
                                               String[] args, @Nullable BlockPos targetPos) {
            if (args.length == 1) {
                return getListOfStringsMatchingLastWord(args, "report", "toggle", "reload");
            }
            return Collections.emptyList();
        }
    }
}
