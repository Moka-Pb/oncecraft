package io.github.zero_pb.oncecraft.mixin;

import io.github.zero_pb.oncecraft.BlockedResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Guards the inventory menu's 2x2 result slot (slot 0) against
 * shift-click crafting around the blocked marker placed by
 * {@link CraftingGridMixin}.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void oncecraft$blockQuickMove(Player player, int index,
                                          CallbackInfoReturnable<ItemStack> cir) {
        if (index == 0 && BlockedResult.isBlocked(
                ((AbstractContainerMenu) (Object) this).getSlot(0).getItem())) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
