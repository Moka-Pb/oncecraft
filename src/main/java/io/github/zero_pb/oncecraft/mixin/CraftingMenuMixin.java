package io.github.zero_pb.oncecraft.mixin;

import io.github.zero_pb.oncecraft.BlockedResult;
import io.github.zero_pb.oncecraft.config.OnceCraftConfig;
import io.github.zero_pb.oncecraft.data.CraftedItemsProvider;
import io.github.zero_pb.oncecraft.data.WorldCraftedData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * After vanilla computes the crafting result, swap in the blocked marker
 * when the result is a restricted item this player has already crafted.
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @Shadow
    @Final
    private ResultContainer resultSlots;

    @Shadow
    @Final
    private Player player;

    @Inject(method = "slotsChanged", at = @At("RETURN"))
    private void oncecraft$blockResult(Container container, CallbackInfo ci) {
        if (player.level().isClientSide) {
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
        WorldCraftedData world = WorldCraftedData.get(player.level());
        if (world != null && world.hasAutoCrafted(id)) {
            resultSlots.setItem(0, BlockedResult.makeIndicator(result));
            ((CraftingMenu) (Object) this).broadcastChanges();
            BlockedResult.notifyBlocked(player, result);
            return;
        }
        player.getCapability(CraftedItemsProvider.CAP).ifPresent(cap -> {
            if (cap.hasCrafted(id)) {
                resultSlots.setItem(0, BlockedResult.makeIndicator(result));
                ((CraftingMenu) (Object) this).broadcastChanges();
                BlockedResult.notifyBlocked(player, result);
            }
        });
    }

    /** Shift-clicking the result slot must not craft around the marker. */
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void oncecraft$blockQuickMove(Player player, int index,
                                          CallbackInfoReturnable<ItemStack> cir) {
        if (index == 0 && BlockedResult.isBlocked(resultSlots.getItem(0))) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
