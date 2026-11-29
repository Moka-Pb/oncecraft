package io.github.zero_pb.oncecraft.mixin;

import io.github.zero_pb.oncecraft.BlockedResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Belt and braces: even if a take is attempted, never "craft" the marker. */
@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void oncecraft$onTake(Player player, ItemStack stack, CallbackInfo ci) {
        if (BlockedResult.isBlocked(stack)) {
            ci.cancel();
        }
    }
}
