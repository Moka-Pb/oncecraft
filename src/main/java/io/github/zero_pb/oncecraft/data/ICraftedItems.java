package io.github.zero_pb.oncecraft.data;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/** Per-player record of restricted items the player has already crafted. */
public interface ICraftedItems {
    boolean hasCrafted(ResourceLocation id);

    /** Records a first craft. Returns true when it was newly recorded. */
    boolean addCrafted(ResourceLocation id);

    /** Removes one record. Returns true when it was present. */
    boolean removeCrafted(ResourceLocation id);

    void clearCrafted();

    Set<ResourceLocation> getCrafted();

    void copyFrom(ICraftedItems other);
}
