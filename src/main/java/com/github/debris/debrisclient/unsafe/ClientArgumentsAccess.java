package com.github.debris.debrisclient.unsafe;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.xpple.clientarguments.arguments.CResourceArgument;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.function.BiFunction;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;

public class ClientArgumentsAccess {
    public static <T> RequiredArgumentBuilder<FabricClientCommandSource, ?> ofRegistryKey(
            String argument,
            ResourceKey<Registry<T>> registryKey,
            BiFunction<CommandContext<FabricClientCommandSource>, Holder.Reference<T>, Integer> execution
    ) {
        return argument(argument, CResourceArgument.resource(registryKey))
                .executes(ctx -> execution.apply(ctx, CResourceArgument.getResource(ctx, argument, registryKey)));
    }
}
