package com.github.debris.debrisclient.command;

import com.github.debris.debrisclient.unsafe.ClientArgumentsAccess;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class CommandFactory {
    public static final SuggestionProvider<FabricClientCommandSource> PLAYER_SUGGESTION =
            (ctx, builder) ->
                    SuggestionContext.suggest(getPlayerSuggestions(ctx.getSource()), builder);

    public static <T> RequiredArgumentBuilder<FabricClientCommandSource, ?> ofRegistryKey(
            ResourceKey<Registry<T>> registryKey,
            BiFunction<CommandContext<FabricClientCommandSource>, Holder.Reference<T>, Integer> execution
    ) {
        return ofRegistryKey(registryKey.identifier().getPath(), registryKey, execution);
    }

    public static <T> RequiredArgumentBuilder<FabricClientCommandSource, ?> ofRegistryKey(
            String argument,
            ResourceKey<Registry<T>> registryKey,
            BiFunction<CommandContext<FabricClientCommandSource>, Holder.Reference<T>, Integer> execution
    ) {
        return ClientArgumentsAccess.ofRegistryKey(argument, registryKey, execution);
    }

    public static Collection<String> getPlayerSuggestions(FabricClientCommandSource source) {
        Set<String> players = new LinkedHashSet<>(List.of("Steve", "Alex"));
        ClientPacketListener connection = source.getClient().getConnection();
        if (connection != null) {
            connection.getOnlinePlayers().forEach(player -> players.add(player.getProfile().name()));
        }
        return players;
    }

    /**
     * Requires immutable
     */
    public static SuggestionProvider<FabricClientCommandSource> suggestMatching(Collection<String> candidates) {
        return (
                ctx,
                builder
        ) -> SuggestionContext.suggest(candidates, builder);
    }

    public static SuggestionProvider<FabricClientCommandSource> suggestMatching(Supplier<Stream<String>> candidates) {
        return (
                ctx,
                builder
        ) -> SuggestionContext.suggest(candidates.get(), builder);
    }

}
