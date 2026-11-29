package io.github.zero_pb.oncecraft.data;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CraftedItems implements ICraftedItems {
    private final Set<ResourceLocation> crafted = new HashSet<>();

    @Override
    public boolean hasCrafted(ResourceLocation id) {
        return crafted.contains(id);
    }

    @Override
    public boolean addCrafted(ResourceLocation id) {
        return crafted.add(id);
    }

    @Override
    public boolean removeCrafted(ResourceLocation id) {
        return crafted.remove(id);
    }

    @Override
    public void clearCrafted() {
        crafted.clear();
    }

    @Override
    public Set<ResourceLocation> getCrafted() {
        return Collections.unmodifiableSet(crafted);
    }

    @Override
    public void copyFrom(ICraftedItems other) {
        crafted.clear();
        crafted.addAll(other.getCrafted());
    }
}
