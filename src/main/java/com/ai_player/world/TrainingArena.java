package com.ai_player.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TrainingArena {

    public static void buildArena(ServerLevel level, BlockPos center, int radius){
        
        resetArena(level, center, radius);
        BlockState floor = Blocks.BEDROCK.defaultBlockState();
        for (int dx = -radius; dx   <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos floorPos = center.offset(dx, -1, dz);
                level.setBlock(floorPos, floor, 3);
            }
        }
    }

    private static void resetArena(ServerLevel level, BlockPos center, int radius) {
        int reset_darius = radius + 64;
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        for (int dx = - reset_darius; dx <= reset_darius; dx++) {
            for (int dz = -reset_darius; dz <= reset_darius; dz++) {
                BlockPos floorPos = center.offset(dx, -1, dz);
                level.setBlock(floorPos, grass, 3);
            }
        }
    }
}
