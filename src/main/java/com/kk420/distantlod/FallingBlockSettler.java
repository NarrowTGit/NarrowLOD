package com.kk420.distantlod;

import java.util.ArrayDeque;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Falling blocks in chunks that are loaded but outside simulation distance never tick, so they hang in the air
 * (and get saved that way). This finishes their fall instantly: the block is placed where it would land and
 * the entity is removed.
 *
 * Memory: the only state is a small queue of entities that already exist; it is emptied every tick and
 * holds no references to anything else. Nothing is cached per chunk or per block.
 */
public final class FallingBlockSettler {
    // Server-thread only. Holds at most the falling blocks found since the last tick.
    private static final ArrayDeque<FallingBlockEntity> QUEUE = new ArrayDeque<>();

    private FallingBlockSettler() {}

    /** Catch frozen falling blocks the moment they load from disk or spawn in a non-ticking chunk. */
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!ServerConfig.settle) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof FallingBlockEntity fb && isFrozen(level, fb)) {
            QUEUE.add(fb);
        }
    }

    /** Settle the queue a few at a time, and periodically sweep for blocks that froze after joining. */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!ServerConfig.settle) {
            QUEUE.clear();
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        if (level.getGameTime() % ServerConfig.scanInterval == 0L) {
            for (Entity e : level.getAllEntities()) {
                if (e instanceof FallingBlockEntity fb && isFrozen(level, fb)) QUEUE.add(fb);
            }
        }

        int budget = ServerConfig.maxPerTick;
        int n = QUEUE.size();
        for (int i = 0; i < n; i++) {
            FallingBlockEntity fb = QUEUE.poll();
            if (fb == null || fb.isRemoved()) continue;          // landed, unloaded or killed: forget it
            if (fb.level() != level || budget <= 0) {           // another dimension, or over this tick's budget
                QUEUE.add(fb);
                continue;
            }
            if (isFrozen(level, fb)) {
                settle(level, fb);
                budget--;
            }
        }
    }

    /** Release every reference when the world closes so nothing outlives it. */
    public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        QUEUE.clear();
    }

    private static boolean isFrozen(ServerLevel level, FallingBlockEntity fb) {
        BlockPos pos = fb.blockPosition();
        return level.isLoaded(pos) && !level.isPositionEntityTicking(pos);
    }

    private static void settle(ServerLevel level, FallingBlockEntity fb) {
        BlockState state = fb.getBlockState();
        Block block = state.getBlock();
        if (fb.blockData != null || block instanceof BrushableBlock) return; // suspicious sand/gravel keep their loot

        // Icicles, pointed dripstone and similar: they shatter on landing instead of becoming a block.
        // Break them the way they would on landing.
        if (!(block instanceof FallingBlock falling)) {
            if (!ServerConfig.breakFallables || !(block instanceof Fallable)) return;
            // No item drop: it would just hang frozen in the same non-ticking chunk.
            fb.callOnBrokenAfterFall(block, fb.blockPosition());
            fb.discard();
            return;
        }

        BlockPos.MutableBlockPos pos = fb.blockPosition().mutable();
        int minY = level.getMinBuildHeight();
        if (pos.getY() < minY || pos.getY() >= level.getMaxBuildHeight()) return;

        // Walk down to where the block would come to rest (same column, so it stays inside loaded chunks).
        while (pos.getY() > minY && FallingBlock.isFree(level.getBlockState(pos.below()))) {
            pos.move(Direction.DOWN);
        }
        BlockState replaced = level.getBlockState(pos);
        if (!(replaced.canBeReplaced() || FallingBlock.isFree(replaced)) || !state.canSurvive(level, pos)) {
            return; // no valid spot; leave it for vanilla once the chunk ticks again
        }

        // UPDATE_CLIENTS only: no neighbour updates, so this never starts a new chain of falling blocks.
        if (level.setBlock(pos, state, Block.UPDATE_CLIENTS)) {
            falling.onLand(level, pos, state, replaced, fb);
            fb.discard();
        }
    }
}
