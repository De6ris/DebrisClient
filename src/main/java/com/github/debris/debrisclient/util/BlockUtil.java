package com.github.debris.debrisclient.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class BlockUtil {
    @SuppressWarnings("RedundantIfStatement")
    public static boolean canDig(BlockState state) {
        if (state.isAir()) return false;
        Block block = state.getBlock();
        if (block.defaultDestroyTime() == -1.0F) return false;
        if (block instanceof LiquidBlock) return false;
        return true;
    }

    public static boolean isContainer(Level world, BlockPos pos) {
        return world.getBlockState(pos).hasBlockEntity() && world.getChunk(pos).getBlockEntity(pos) instanceof MenuConstructor;
    }

    @SuppressWarnings("LoopStatementThatDoesntLoop")
    public static Block fromBlockOrTag(String id) {
        do {
            if (id.startsWith("#")) {
                Identifier key = Identifier.tryParse(id.substring(1));
                if (key == null) break;
                Optional<Holder<Block>> optional = BuiltInRegistries.BLOCK.get(TagKey.create(Registries.BLOCK, key))
                        .flatMap(x -> x.stream().findFirst());
                if (optional.isPresent()) return optional.get().value();
                break;
            }

            Identifier key = Identifier.tryParse(id);
            if (key == null) break;
            return BuiltInRegistries.BLOCK.getValue(key);
        } while (false);

        return Blocks.AIR;
    }
}
