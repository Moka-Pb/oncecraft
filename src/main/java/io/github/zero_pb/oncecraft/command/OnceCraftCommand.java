package io.github.zero_pb.oncecraft.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.zero_pb.oncecraft.data.CraftedItemsProvider;
import io.github.zero_pb.oncecraft.data.WorldCraftedData;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.TreeSet;

/**
 * Self-service inspection and reset for a player's own records:
 * {@code /oncecraft list}, {@code /oncecraft reset [item]}.
 */
public final class OnceCraftCommand {
    private OnceCraftCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher,
                                CommandBuildContext buildContext) {
        dispatcher.register(Commands.literal("oncecraft")
                .then(Commands.literal("list")
                        .executes(ctx -> list(ctx.getSource())))
                .then(Commands.literal("reset")
                        .executes(ctx -> resetAll(ctx.getSource()))
                        .then(Commands.argument("item", ItemArgument.item(buildContext))
                                .executes(ctx -> resetOne(ctx.getSource(),
                                        ItemArgument.getItem(ctx, "item").getItem())))));
    }

    private static ServerPlayer player(CommandSourceStack source) throws CommandSyntaxException {
        return source.getPlayerOrException();
    }

    private static int list(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = player(source);
        player.getCapability(CraftedItemsProvider.CAP).ifPresent(cap -> {
            Set<ResourceLocation> crafted = cap.getCrafted();
            if (crafted.isEmpty()) {
                source.sendSuccess(
                        () -> Component.translatable("oncecraft.command.list_empty"), false);
            } else {
                source.sendSuccess(
                        () -> Component.translatable("oncecraft.command.list_count", crafted.size()),
                        false);
                for (ResourceLocation id : new TreeSet<>(crafted)) {
                    source.sendSuccess(() -> Component.literal("- ").append(itemName(id)), false);
                }
            }
        });
        WorldCraftedData world = WorldCraftedData.get(source.getServer());
        if (world != null && !world.getAutoCrafted().isEmpty()) {
            Set<ResourceLocation> auto = world.getAutoCrafted();
            source.sendSuccess(
                    () -> Component.translatable("oncecraft.command.list_auto_count", auto.size()),
                    false);
            for (ResourceLocation id : new TreeSet<>(auto)) {
                source.sendSuccess(() -> Component.literal("- ").append(itemName(id)), false);
            }
        }
        return 1;
    }

    private static Component itemName(ResourceLocation id) {
        Item item = ForgeRegistries.ITEMS.getValue(id);
        return item != null
                ? Component.translatable(item.getDescriptionId())
                : Component.literal(id.toString());
    }

    private static int resetAll(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = player(source);
        int[] count = {0};
        player.getCapability(CraftedItemsProvider.CAP).ifPresent(cap -> {
            count[0] += cap.getCrafted().size();
            cap.clearCrafted();
        });
        WorldCraftedData world = WorldCraftedData.get(source.getServer());
        if (world != null) {
            count[0] += world.size();
            world.clear();
        }
        source.sendSuccess(
                () -> Component.translatable("oncecraft.command.reset_all", count[0]), false);
        return 1;
    }

    private static int resetOne(CommandSourceStack source, Item item) throws CommandSyntaxException {
        ServerPlayer player = player(source);
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return 0;
        }
        boolean[] removed = {false};
        player.getCapability(CraftedItemsProvider.CAP).ifPresent(cap -> {
            if (cap.removeCrafted(id)) {
                removed[0] = true;
            }
        });
        WorldCraftedData world = WorldCraftedData.get(source.getServer());
        if (world != null && world.remove(id)) {
            removed[0] = true;
        }
        if (removed[0]) {
            source.sendSuccess(() -> Component.translatable("oncecraft.command.reset_one",
                    Component.translatable(item.getDescriptionId())), false);
        } else {
            source.sendSuccess(() -> Component.translatable("oncecraft.command.not_recorded",
                    Component.translatable(item.getDescriptionId())), false);
        }
        return 1;
    }
}
