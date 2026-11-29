package io.github.zero_pb.oncecraft.mixin.ae2;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import io.github.zero_pb.oncecraft.config.OnceCraftConfig;
import io.github.zero_pb.oncecraft.data.WorldCraftedData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

/**
 * AE2 compat (applied only when AE2 is installed, see
 * {@code OnceCraftMixinPlugin}): pattern providers refuse to start a
 * pattern whose output is a restricted item that has already been
 * crafted in this world, and a successful push records that output as
 * autocrafted.
 *
 * <p>This is the single choke point for AE2 autocrafting: every CPU job
 * — crafting patterns sent to a molecular assembler and processing
 * patterns sent to machines alike — goes through
 * {@code PatternProviderLogic.pushPattern}. Refusing the push consumes
 * nothing; the job simply waits, like it does for a busy machine.
 *
 * <p>Recording happens at push time rather than at completion: once the
 * provider has pushed, the operation is committed and finishes unless
 * the job is cancelled. {@code /oncecraft reset} clears a record made
 * for a cancelled job.
 */
@Mixin(targets = "appeng.helpers.patternprovider.PatternProviderLogic", remap = false)
public abstract class PatternProviderLogicMixin {
    @Shadow(remap = false)
    private PatternProviderLogicHost host;

    @Unique
    private Level oncecraft$level() {
        if (host == null || host.getBlockEntity() == null) {
            return null;
        }
        return host.getBlockEntity().getLevel();
    }

    /** Restricted output item ids of this pattern (empty when none are restricted). */
    @Unique
    private Set<ResourceLocation> oncecraft$restrictedOutputs(IPatternDetails details) {
        Set<ResourceLocation> out = new HashSet<>();
        for (var stack : details.getOutputs()) {
            if (stack.what() instanceof AEItemKey itemKey) {
                Item item = itemKey.getItem();
                if (item != null && OnceCraftConfig.isRestricted(item)) {
                    ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                    if (id != null) {
                        out.add(id);
                    }
                }
            }
        }
        return out;
    }

    @Inject(method = "pushPattern", at = @At("HEAD"), cancellable = true, remap = false)
    private void oncecraft$blockPush(IPatternDetails details, KeyCounter[] inputHolder,
                                     CallbackInfoReturnable<Boolean> cir) {
        if (!OnceCraftConfig.autoCraftEnabled()) {
            return;
        }
        WorldCraftedData world = WorldCraftedData.get(oncecraft$level());
        if (world == null) {
            return;
        }
        for (ResourceLocation id : oncecraft$restrictedOutputs(details)) {
            if (world.hasCrafted(id)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }

    @Inject(method = "pushPattern", at = @At("RETURN"), remap = false)
    private void oncecraft$recordPush(IPatternDetails details, KeyCounter[] inputHolder,
                                      CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        if (!OnceCraftConfig.autoCraftEnabled()) {
            return;
        }
        WorldCraftedData world = WorldCraftedData.get(oncecraft$level());
        if (world == null) {
            return;
        }
        for (ResourceLocation id : oncecraft$restrictedOutputs(details)) {
            world.recordAutoCrafted(id);
        }
    }
}
