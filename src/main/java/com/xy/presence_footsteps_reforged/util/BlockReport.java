package com.xy.presence_footsteps_reforged.util;

import com.google.gson.stream.JsonWriter;
import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;

public class BlockReport {
    private final Path loc;

    public BlockReport(String baseName) {
        this.loc = getUniqueFileName(
                Minecraft.getMinecraft().gameDir.toPath().resolve(PresenceFootsteps.MOD_ID),
                baseName, ".json");
    }

    public CompletableFuture<?> execute(@Nullable Predicate<IBlockState> filter) {
        return CompletableFuture.runAsync(() -> {
            try {
                this.writeReport(filter);
                this.printResults();
            } catch (Exception e) {
                ITextComponent msg = new TextComponentTranslation("pf.report.error", e.getMessage());
                msg.getStyle().setColor(TextFormatting.RED);
                addMessage(msg);
            }
        });
    }

    private void writeReport(@Nullable Predicate<IBlockState> filter) throws IOException {
        Files.createDirectories(this.loc.getParent());
        try (JsonObjectWriter writer = JsonObjectWriter.of(
                new JsonWriter(Files.newBufferedWriter(this.loc)))) {
            writer.object(() -> {
                Map<String, SoundType> groups = new HashMap<>();
                writer.object("blocks", () -> {
                    for (Block block : Block.REGISTRY) {
                        IBlockState state = block.getDefaultState();
                        SoundType group = block.getSoundType();
                        if (group != null && group.getStepSound() != null) {
                            String substrate = String.format(Locale.ENGLISH, "%.2f_%.2f",
                                    group.getVolume(), group.getPitch());
                            groups.put(group.getStepSound().getSoundName().toString()
                                    + "@" + substrate, group);
                        }
                        if (filter == null || filter.test(state)) {
                            ResourceLocation id = Block.REGISTRY.getNameForObject(block);
                            writer.object(id.toString(), () -> {
                                String className = block.getClass().getCanonicalName();
                                writer.field("class",
                                        className != null ? className : "<anonymous>");
                                writer.field("tags", "");
                                writer.field("sound", getSoundData(group));
                                writer.field("association",
                                        PresenceFootsteps.getInstance().engine
                                                .getIsolator().getBlockMap()
                                                .getAssociation(state, ""));
                            });
                        }
                    }
                });
                writer.array("unmapped_entities", () -> {
                    for (ResourceLocation id : net.minecraft.entity.EntityList
                            .getEntityNameList()) {
                        Class<? extends net.minecraft.entity.Entity> clazz =
                                net.minecraft.entity.EntityList.getClass(id);
                        if (clazz != null && EntityLivingBase.class.isAssignableFrom(clazz)
                                && !PresenceFootsteps.getInstance().engine.getIsolator()
                                        .getLocomotionMap().contains(id)) {
                            writer.writer().value(id.toString());
                        }
                    }
                });
                writer.object("primitives", () -> {
                    for (SoundType group : groups.values()) {
                        String substrate = String.format(Locale.ENGLISH, "%.2f_%.2f",
                                group.getVolume(), group.getPitch());
                        String key = group.getStepSound().getSoundName().toString()
                                + "@" + substrate;
                        writer.field(key,
                                PresenceFootsteps.getInstance().engine.getIsolator()
                                        .getPrimitiveMap().getAssociation(group, substrate));
                    }
                });
            });
        }
    }

    private String getSoundData(@Nullable SoundType group) {
        if (group == null) return "NULL";
        if (group.getStepSound() == null) return "NO_SOUND";
        return group.getStepSound().getSoundName().getPath();
    }

    private void printResults() {
        ITextComponent fileLink = new TextComponentString(
                this.loc.getFileName().toString());
        Style style = fileLink.getStyle();
        style.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE,
                this.loc.toString()));
        style.setUnderlined(true);
        ITextComponent msg = new TextComponentTranslation("pf.report.save", fileLink);
        msg.getStyle().setColor(TextFormatting.GREEN);
        addMessage(msg);
    }

    /** The report is written on a worker thread, and the chat may only change on the game's own. */
    public static void addMessage(ITextComponent text) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> mc.ingameGUI.getChatGUI().printChatMessage(text));
    }

    static Path getUniqueFileName(Path directory, String baseName, String ext) {
        Path loc = null;
        int counter = 0;
        while (loc == null || Files.exists(loc)) {
            loc = directory.resolve(baseName
                    + (counter == 0 ? "" : "_" + counter) + ext);
            counter++;
        }
        return loc;
    }
}
