package io.github.zero_pb.oncecraft.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * World-wide record of restricted items that have been crafted, kept in
 * the overworld's data storage so it survives restarts.
 *
 * <p>Two sets are kept:
 * <ul>
 *   <li>{@code crafted} — every restricted item crafted at least once in
 *       this world, by hand or by machine. Autocrafting is blocked for
 *       anything in this set.</li>
 *   <li>{@code craftedByAuto} — the subset produced by autocrafting (AE2
 *       pattern pushes, fake-player crafting events). Hand crafting is
 *       blocked for these too: the machine already exists in the world,
 *       whoever asked the network to make it.</li>
 * </ul>
 *
 * <p>Hand crafting additionally keeps its per-player record (the
 * capability); this data only adds the world side that autocrafting,
 * which has no player, needs.
 */
public class WorldCraftedData extends SavedData {
    private static final String NAME = "oncecraft_world_crafted";
    private static final String KEY_CRAFTED = "Crafted";
    private static final String KEY_CRAFTED_BY_AUTO = "CraftedByAuto";

    /** The running server, for callers that have no level at hand (recipe assemble). */
    private static volatile MinecraftServer currentServer;

    private final Set<ResourceLocation> crafted = new HashSet<>();
    private final Set<ResourceLocation> craftedByAuto = new HashSet<>();

    public WorldCraftedData() {
    }

    public static void setCurrentServer(@Nullable MinecraftServer server) {
        currentServer = server;
    }

    @Nullable
    public static WorldCraftedData get(MinecraftServer server) {
        if (server == null) {
            return null;
        }
        return server.overworld().getDataStorage()
                .computeIfAbsent(WorldCraftedData::load, WorldCraftedData::new, NAME);
    }

    @Nullable
    public static WorldCraftedData get(Level level) {
        if (level == null) {
            return null;
        }
        return get(level.getServer());
    }

    /** Data for the currently running server, or null when no server is up (e.g. a remote client). */
    @Nullable
    public static WorldCraftedData getCurrent() {
        return get(currentServer);
    }

    public boolean hasCrafted(ResourceLocation id) {
        return crafted.contains(id);
    }

    public boolean hasAutoCrafted(ResourceLocation id) {
        return craftedByAuto.contains(id);
    }

    /** Record a craft by any route (feeds the autocraft gate). */
    public void recordCrafted(ResourceLocation id) {
        if (crafted.add(id)) {
            setDirty();
        }
    }

    /** Record a craft performed by a machine / autocraft system. */
    public void recordAutoCrafted(ResourceLocation id) {
        recordCrafted(id);
        if (craftedByAuto.add(id)) {
            setDirty();
        }
    }

    /** Remove one item from both sets. Returns true when anything changed. */
    public boolean remove(ResourceLocation id) {
        boolean changed = crafted.remove(id) | craftedByAuto.remove(id);
        if (changed) {
            setDirty();
        }
        return changed;
    }

    public void clear() {
        crafted.clear();
        craftedByAuto.clear();
        setDirty();
    }

    public int size() {
        return crafted.size();
    }

    public Set<ResourceLocation> getAutoCrafted() {
        return Collections.unmodifiableSet(craftedByAuto);
    }

    public static WorldCraftedData load(CompoundTag tag) {
        WorldCraftedData data = new WorldCraftedData();
        readInto(tag, KEY_CRAFTED, data.crafted);
        readInto(tag, KEY_CRAFTED_BY_AUTO, data.craftedByAuto);
        return data;
    }

    private static void readInto(CompoundTag tag, String key, Set<ResourceLocation> out) {
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                out.add(id);
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put(KEY_CRAFTED, writeFrom(crafted));
        tag.put(KEY_CRAFTED_BY_AUTO, writeFrom(craftedByAuto));
        return tag;
    }

    private static ListTag writeFrom(Set<ResourceLocation> ids) {
        ListTag list = new ListTag();
        for (ResourceLocation id : ids) {
            list.add(StringTag.valueOf(id.toString()));
        }
        return list;
    }
}
