package io.github.zero_pb.oncecraft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The marker stack shown in the crafting result slot in place of an item
 * the player has already crafted once. It carries a marker tag so the
 * mixins can recognise it and refuse to hand it out.
 */
public final class BlockedResult {
    public static final String MARKER = "oncecraft_blocked";

    private static final long NOTIFY_COOLDOWN_MS = 5000;
    private static final Map<UUID, Long> LAST_NOTIFIED = new ConcurrentHashMap<>();

    private BlockedResult() {
    }

    public static ItemStack makeIndicator(ItemStack original) {
        ItemStack indicator = new ItemStack(Items.BARRIER);
        indicator.setHoverName(Component.translatable("oncecraft.blocked.name"));
        CompoundTag display = indicator.getOrCreateTagElement("display");
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(
                Component.translatable("oncecraft.blocked.lore", original.getHoverName()))));
        display.put("Lore", lore);
        indicator.getOrCreateTag().putBoolean(MARKER, true);
        return indicator;
    }

    public static boolean isBlocked(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean(MARKER);
    }

    /** Action-bar notice, throttled so moving items in the grid stays quiet. */
    public static void notifyBlocked(Player player, ItemStack original) {
        long now = System.currentTimeMillis();
        Long last = LAST_NOTIFIED.get(player.getUUID());
        if (last != null && now - last < NOTIFY_COOLDOWN_MS) {
            return;
        }
        LAST_NOTIFIED.put(player.getUUID(), now);
        player.displayClientMessage(
                Component.translatable("oncecraft.blocked.message", original.getHoverName()), true);
    }
}
