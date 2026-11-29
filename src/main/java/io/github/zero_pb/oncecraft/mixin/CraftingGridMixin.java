package io.github.zero_pb.oncecraft.mixin;

import io.github.zero_pb.oncecraft.BlockedResult;
import io.github.zero_pb.oncecraft.config.OnceCraftConfig;
import io.github.zero_pb.oncecraft.data.CraftedItemsProvider;
import io.github.zero_pb.oncecraft.data.WorldCraftedData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Places the blocked marker: after vanilla computes the crafting result,
 * if the result is a restricted item this player has already crafted (or
 * one that autocrafting already produced), the result slot content is
 * replaced with the marker.
 *
 * <p>The injection point is the shared static helper
 * {@code CraftingMenu.slotChangedCraftingGrid}, which both the crafting
 * table menu and the inventory menu (2x2 grid) call to update their
 * result — {@code InventoryMenu} is not a {@code CraftingMenu} subclass,
 * so hooking only {@code CraftingMenu.slotsChanged} would miss the 2x2
 * grid (fixed in v0.2.1).
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingGridMixin {
    @Inject(method = "slotChangedCraftingGrid", at = @At("RETURN"))
    private static void oncecraft$blockResult(AbstractContainerMenu menu, Level level, Player player,
                                              CraftingContainer craftSlots, ResultContainer resultSlots,
                                              CallbackInfo ci) {
        if (level.isClientSide) {
            return;
        }
        ItemStack result = resultSlots.getItem(0);
        if (result.isEmpty() || BlockedResult.isBlocked(result)) {
            return;
        }
        if (!OnceCraftConfig.isRestricted(result.getItem())) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(result.getItem());
        if (id == null) {
            return;
        }
        // Blocked when this player already crafted it by hand, or when a
        // machine already produced it via autocrafting (world record).
        WorldCraftedData world = WorldCraftedData.get(level);
        if (world != null && world.hasAutoCrafted(id)) {
            resultSlots.setItem(0, BlockedResult.makeIndicator(result));
            menu.broadcastChanges();
            BlockedResult.notifyBlocked(player, result);
            return;
        }
        player.getCapability(CraftedItemsProvider.CAP).ifPresent(cap -> {
            if (cap.hasCrafted(id)) {
                resultSlots.setItem(0, BlockedResult.makeIndicator(result));
                menu.broadcastChanges();
                BlockedResult.notifyBlocked(player, result);
            }
        });
    }
}
