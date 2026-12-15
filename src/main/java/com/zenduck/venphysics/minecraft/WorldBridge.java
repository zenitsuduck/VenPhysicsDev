package com.zenduck.venphysics.minecraft;

import com.zenduck.venphysics.fluid.FluidGrid;
import com.zenduck.venphysics.fluid.FluidSimulator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/** First in-world bridge: samples a small area around each player and writes the fluid solver result back. */
public final class WorldBridge {
    private static final int RADIUS_XZ = 4;
    private static final int BELOW = 2;
    private static final int ABOVE = 3;
    private static final int SIZE = RADIUS_XZ * 2 + 1;
    private static final FluidSimulator SIMULATOR = new FluidSimulator();

    private WorldBridge() {}

    public static void tickPlayer(Player player) {
        if (player.isSpectator() || player.isRemoved()) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        BlockPos center = player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int height = BELOW + ABOVE + 1;
        FluidGrid grid = new FluidGrid(SIZE, height, SIZE);
        boolean foundWater = false;

        // Convert the local Minecraft block volume into the engine's 0..1000 fluid grid.
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < height; y++) for (int z = 0; z < SIZE; z++) {
            pos.set(center.getX() + x - RADIUS_XZ, center.getY() + y - BELOW, center.getZ() + z - RADIUS_XZ);
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() == Blocks.WATER) {
                int vanillaLevel = state.getValue(LiquidBlock.LEVEL);
                int amount = vanillaLevel == 0 ? FluidGrid.MAX_AMOUNT : Math.max(125, 1000 - vanillaLevel * 125);
                grid.set(x, y, z, amount);
                foundWater = true;
            } else if (!state.isAir()) {
                grid.setSolid(x, y, z, true);
            }
        }
        if (!foundWater) return;

        SIMULATOR.step(grid);

        // Apply only to air and ordinary water blocks; other blocks are never replaced.
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < height; y++) for (int z = 0; z < SIZE; z++) {
            pos.set(center.getX() + x - RADIUS_XZ, center.getY() + y - BELOW, center.getZ() + z - RADIUS_XZ);
            BlockState oldState = level.getBlockState(pos);
            if (oldState.getBlock() != Blocks.WATER && !oldState.isAir()) continue;

            int amount = grid.get(x, y, z);
            if (amount < 125) {
                if (oldState.getBlock() == Blocks.WATER) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            } else {
                int vanillaLevel = amount >= 1000 ? 0 : Math.max(1, Math.min(7, 8 - (amount * 7 / 1000)));
                BlockState newState = Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, vanillaLevel);
                if (!newState.equals(oldState)) level.setBlock(pos, newState, 2);
            }
        }
    }
}
