package io.github.zero_pb.oncecraft.mixin;

import io.github.zero_pb.oncecraft.config.OnceCraftConfig;
import io.github.zero_pb.oncecraft.data.WorldCraftedData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Blocks recipe-based autocrafters (AE2's molecular assembler and any
 * other machine that crafts through a transient grid) from producing a
 * restricted item that has already been crafted in this world.
 *
 * <p>The check is limited to {@link TransientCraftingContainer}: a
 * player's own crafting table / inventory grid uses a plain
 * {@link CraftingContainer} and is handled by the crafting-menu mixins
 * instead, so merely viewing a result never counts as a craft here.
 * Returning {@link ItemStack#EMPTY} makes the AE2 molecular assembler
 * treat the craft as "not ready" — it produces nothing and does not
 * consume the ingredients (verified against AE2 15.2.10 sources).
 */
@Mixin({ShapedRecipe.class, ShapelessRecipe.class})
public abstract class RecipeAssembleMixin {
    @Inject(method = "assemble", at = @At("RETURN"), cancellable = true)
    private void oncecraft$blockAutoCraft(CraftingContainer container, RegistryAccess access,
                                          CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (result.isEmpty()) {
            return;
        }
        if (!(container instanceof TransientCraftingContainer)) {
            return;
        }
        if (!OnceCraftConfig.autoCraftEnabled()) {
            return;
        }
        if (!OnceCraftConfig.isRestricted(result.getItem())) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(result.getItem());
        if (id == null) {
            return;
        }
        WorldCraftedData world = WorldCraftedData.getCurrent();
        if (world != null && world.hasCrafted(id)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
