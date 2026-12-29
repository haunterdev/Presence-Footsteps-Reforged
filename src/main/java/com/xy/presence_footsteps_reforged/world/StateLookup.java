package com.xy.presence_footsteps_reforged.world;

import com.xy.presence_footsteps_reforged.PresenceFootsteps;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;

public class StateLookup implements Lookup<IBlockState> {
    private final Map<String, Bucket> substrates = new LinkedHashMap<>();

    @Override
    public String getAssociation(IBlockState state, String substrate) {
        Bucket bucket = this.substrates.get(substrate);
        if (bucket == null) {
            bucket = Bucket.EMPTY;
        }
        return bucket.get(state).value;
    }

    @Override
    public Set<String> getSubstrates() {
        return this.substrates.keySet();
    }

    @Override
    public void add(String key, String value) {
        if (!Emitter.isResult(value)) {
            PresenceFootsteps.logger.info("Skipping non-result value " + key + "=" + value);
            return;
        }
        Key k = Key.of(key, value);
        Bucket bucket = this.substrates.get(k.substrate);
        if (bucket == null) {
            bucket = new SubstrateBucket();
            this.substrates.put(k.substrate, bucket);
        }
        bucket.add(k);
    }

    @Override
    public boolean contains(IBlockState state) {
        for (Bucket substrate : this.substrates.values()) {
            if (substrate.contains(state)) {
                return true;
            }
        }
        return false;
    }

    private interface Bucket {
        Bucket EMPTY = state -> Key.NULL;

        default void add(Key key) {
        }

        Key get(IBlockState state);

        default boolean contains(IBlockState state) {
            return false;
        }
    }

    private static class SubstrateBucket implements Bucket {
        private final KeyList wildcards = new KeyList();
        private final Map<ResourceLocation, TileBucket> blocks = new LinkedHashMap<>();
        private final Map<ResourceLocation, TileBucket> tags = new LinkedHashMap<>();
        private final Map<IBlockState, Bucket> tagged = new HashMap<>();

        @Override
        public void add(Key key) {
            if (key.isWildcard) {
                this.wildcards.add(key);
            } else {
                (key.isTag ? this.tags : this.blocks)
                        .computeIfAbsent(key.identifier, id -> new TileBucket())
                        .add(key);
            }
        }

        @Override
        public Key get(IBlockState state) {
            Key association = this.getTile(state).get(state);
            return association == Key.NULL ? this.wildcards.findMatch(state) : association;
        }

        @Override
        public boolean contains(IBlockState state) {
            return this.getTile(state).contains(state)
                    || this.wildcards.findMatch(state) != Key.NULL;
        }

        private Bucket getTile(IBlockState state) {
            TileBucket tile = this.blocks.get(Block.REGISTRY.getNameForObject(state.getBlock()));
            if (tile != null) {
                return tile;
            }
            return this.tagged.computeIfAbsent(state, s -> {
                for (Map.Entry<ResourceLocation, TileBucket> entry : this.tags.entrySet()) {
                    if (BlockTags.contains(entry.getKey(), s)) {
                        return entry.getValue();
                    }
                }
                return Bucket.EMPTY;
            });
        }
    }

    private static class TileBucket implements Bucket {
        private final Map<IBlockState, Key> cache = new HashMap<>();
        private final KeyList keys = new KeyList();

        @Override
        public void add(Key key) {
            this.keys.add(key);
        }

        @Override
        public Key get(IBlockState state) {
            if (this.cache.containsKey(state)) {
                return this.cache.get(state);
            }
            Key result = this.keys.findMatch(state);
            this.cache.put(state, result);
            return result;
        }

        @Override
        public boolean contains(IBlockState state) {
            return this.get(state) != Key.NULL;
        }
    }

    private static class Key {
        public static final Key NULL = new Key(
                new ResourceLocation("air"), "",
                Collections.emptySet(), "UNASSIGNED",
                true, false, false);

        final ResourceLocation identifier;
        final String substrate;
        final Set<Attribute> properties;
        final String value;
        final boolean empty;
        final boolean isTag;
        final boolean isWildcard;

        Key(ResourceLocation identifier, String substrate, Set<Attribute> properties,
            String value, boolean empty, boolean isTag, boolean isWildcard) {
            this.identifier = identifier;
            this.substrate = substrate;
            this.properties = properties;
            this.value = value;
            this.empty = empty;
            this.isTag = isTag;
            this.isWildcard = isWildcard;
        }

        static Key of(String key, String value) {
            boolean isTag = key.indexOf('#') == 0;
            if (isTag) {
                key = key.replaceFirst("#", "");
            }
            String id = key.split("[\\.\\[]")[0];
            boolean isWildcard = id.indexOf('*') == 0;
            ResourceLocation identifier = new ResourceLocation("air");
            if (!isWildcard) {
                if (id.indexOf('^') > -1) {
                    identifier = new ResourceLocation(id.split("\\^")[0]);
                    PresenceFootsteps.logger.warn("Metadata entry for " + key + "=" + value
                            + " was ignored");
                } else {
                    identifier = new ResourceLocation(id);
                }
                if (!isTag && !Block.REGISTRY.containsKey(identifier)) {
                    PresenceFootsteps.logger.warn("Sound registered for unknown block id "
                            + identifier);
                }
            }
            key = key.replace(id, "");
            String substrate = key.replaceFirst("\\[[^\\]]+\\]", "");
            String finalSubstrate = "";
            if (substrate.indexOf('.') > -1) {
                finalSubstrate = substrate.split("\\.")[1];
                key = key.replace(substrate, "");
            }
            Set<Attribute> properties = new LinkedHashSet<>();
            String propStr = key.replace("[", "").replace("]", "");
            for (String line : propStr.split(",")) {
                if (line.indexOf('=') > -1) {
                    properties.add(new Attribute(line));
                }
            }
            boolean empty = properties.isEmpty();
            return new Key(identifier, finalSubstrate, properties, value,
                    empty, isTag, isWildcard);
        }

        private static <T extends Comparable<T>> String valueName(IBlockState state, IProperty<T> property) {
            return property.getName(state.getValue(property));
        }

        boolean matches(IBlockState state) {
            if (this.empty) {
                return true;
            }
            for (Attribute property : this.properties) {
                for (IProperty<?> prop : state.getPropertyKeys()) {
                    if (!prop.getName().equals(property.name)) {
                        continue;
                    }
                    if (!valueName(state, prop).equalsIgnoreCase(property.value)) {
                        return false;
                    }
                }
            }
            return true;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (this.isTag) sb.append('#');
            sb.append(this.identifier);
            sb.append('[');
            for (Attribute a : this.properties) sb.append(a.toString());
            sb.append("].");
            sb.append(this.substrate);
            sb.append('=');
            sb.append(this.value);
            return sb.toString();
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.empty, this.identifier, this.isTag,
                    this.isWildcard, this.properties, this.substrate);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Key)) return false;
            Key other = (Key) obj;
            return this.isTag == other.isTag && this.isWildcard == other.isWildcard
                    && this.empty == other.empty
                    && Objects.equals(this.identifier, other.identifier)
                    && Objects.equals(this.substrate, other.substrate)
                    && Objects.equals(this.properties, other.properties);
        }

        private static class Attribute {
            final String name;
            final String value;

            Attribute(String prop) {
                String[] split = prop.split("=");
                this.name = split[0];
                this.value = split.length > 1 ? split[1] : "";
            }

            @Override
            public String toString() {
                return this.name + "=" + this.value;
            }

            @Override
            public int hashCode() {
                return Objects.hash(this.name, this.value);
            }

            @Override
            public boolean equals(Object obj) {
                return obj instanceof Attribute && this.name.equals(((Attribute) obj).name)
                        && this.value.equals(((Attribute) obj).value);
            }
        }
    }

    private static class KeyList {
        private final Set<Key> priorityKeys = new LinkedHashSet<>();
        private final Set<Key> keys = new LinkedHashSet<>();

        void add(Key key) {
            Set<Key> targetSet = key.empty ? this.keys : this.priorityKeys;
            targetSet.remove(key);
            targetSet.add(key);
        }

        Key findMatch(IBlockState state) {
            for (Key i : this.priorityKeys) {
                if (i.matches(state)) return i;
            }
            for (Key i : this.keys) {
                if (i.matches(state)) return i;
            }
            return Key.NULL;
        }
    }
}
