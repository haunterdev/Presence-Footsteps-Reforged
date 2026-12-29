package com.xy.presence_footsteps_reforged.util;

import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

public class ResourceUtils {
    public static boolean forEach(ResourceLocation id, IResourceManager manager,
                                   Consumer<Reader> consumer) {
        try {
            List<IResource> resources = manager.getAllResources(id);
            int count = 0;
            for (IResource res : resources) {
                try {
                    InputStreamReader stream = new InputStreamReader(res.getInputStream());
                    try {
                        consumer.accept(stream);
                        count++;
                    } finally {
                        stream.close();
                    }
                } catch (Exception e) {
                    PresenceFootsteps.logger.error(
                            "Error encountered loading resource " + id
                                    + " from pack " + res.getResourcePackName(), e);
                }
            }
            return count > 0;
        } catch (Exception e) {
            PresenceFootsteps.logger.error("Error loading resource " + id, e);
            return false;
        }
    }

    public static boolean forEachReverse(ResourceLocation id, IResourceManager manager,
                                          Consumer<Reader> consumer) {
        try {
            List<IResource> resources = manager.getAllResources(id);
            for (int i = resources.size() - 1; i >= 0; i--) {
                IResource res = resources.get(i);
                try {
                    InputStreamReader stream = new InputStreamReader(res.getInputStream());
                    try {
                        consumer.accept(stream);
                    } finally {
                        stream.close();
                    }
                } catch (Exception e) {
                    PresenceFootsteps.logger.error(
                            "Error encountered loading resource " + id
                                    + " from pack " + res.getResourcePackName(), e);
                }
            }
            return !resources.isEmpty();
        } catch (Exception e) {
            PresenceFootsteps.logger.error("Error loading resource " + id, e);
            return false;
        }
    }
}
