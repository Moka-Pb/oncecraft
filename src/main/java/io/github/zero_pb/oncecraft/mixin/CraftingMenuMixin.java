package io.github.zero_pb.oncecraft.mixin;

import io.github.zero_pb.oncecraft.BlockedResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Guards the crafting table's result slot against shift-click crafting
 * around the blocked marker. The marker itself is placed by
 * {@link CraftingGridMixin}.
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @Shadow
    @Final
    private ResultContainer resultSlots;

    /** Shift-clicking the result slot must not craft around the marker. */
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void oncecraft$blockQuickMove(Player player, int index,
                                          CallbackInfoReturnable<ItemStack> cir) {
        if (index == 0 && BlockedResult.isBlocked(resultSlots.getItem(0))) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
