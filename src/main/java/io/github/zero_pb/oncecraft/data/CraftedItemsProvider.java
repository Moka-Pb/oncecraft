package io.github.zero_pb.oncecraft.data;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CraftedItemsProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    public static final Capability<ICraftedItems> CAP =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private final CraftedItems backend = new CraftedItems();
    private final LazyOptional<ICraftedItems> optional = LazyOptional.of(() -> backend);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == CAP ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ResourceLocation id : backend.getCrafted()) {
            list.add(StringTag.valueOf(id.toString()));
        }
        tag.put("crafted", list);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        backend.clearCrafted();
        ListTag list = tag.getList("crafted", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                backend.addCrafted(id);
            }
        }
    }
}
