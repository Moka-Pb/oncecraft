package io.github.zero_pb.oncecraft.event;

import io.github.zero_pb.oncecraft.OnceCraft;
import io.github.zero_pb.oncecraft.command.OnceCraftCommand;
import io.github.zero_pb.oncecraft.config.OnceCraftConfig;
import io.github.zero_pb.oncecraft.data.CraftedItemsProvider;
import io.github.zero_pb.oncecraft.data.WorldCraftedData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = OnceCraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CraftingEvents {
    private CraftingEvents() {
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(new ResourceLocation(OnceCraft.MOD_ID, "crafted_items"),
                    new CraftedItemsProvider());
        }
    }

    /** Keep the records across respawns (death, End return, ...). */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(CraftedItemsProvider.CAP).ifPresent(old ->
                event.getEntity().getCapability(CraftedItemsProvider.CAP)
                        .ifPresent(fresh -> fresh.copyFrom(old)));
        event.getOriginal().invalidateCaps();
    }

    /**
     * Record the first successful craft of every restricted item.
     *
     * <p>Real players record into their per-player capability and into the
     * world record (which is what blocks later autocrafting). Fake players
     * mean a machine did the crafting — AE2's molecular assembler fires
     * this very event with a fake player when an autocraft finishes — so
     * those go to the world record's autocraft set instead.
     */
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        Item item = event.getCrafting().getItem();
        if (!OnceCraftConfig.isRestricted(item)) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return;
        }
        WorldCraftedData world = WorldCraftedData.get(player.level());
        if (player instanceof FakePlayer) {
            if (OnceCraftConfig.autoCraftEnabled() && world != null) {
                world.recordAutoCrafted(id);
            }
            return;
        }
        player.getCapability(CraftedItemsProvider.CAP).ifPresent(cap -> cap.addCrafted(id));
        if (world != null) {
            world.recordCrafted(id);
        }
    }

    /** Track the running server so level-less callers (recipe assemble) can reach the world record. */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        WorldCraftedData.setCurrentServer(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        WorldCraftedData.setCurrentServer(null);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        OnceCraftCommand.register(event.getDispatcher(), event.getBuildContext());
    }
}
