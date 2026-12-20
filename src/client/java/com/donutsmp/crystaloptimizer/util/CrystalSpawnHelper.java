package com.donutsmp.crystaloptimizer.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.Level;

public final class CrystalSpawnHelper {
    private static final double CENTER = 0.5;

    private CrystalSpawnHelper() {
    }

    public static void spawnAt(Level level, BlockPos pos) {
        EndCrystal crystal = new EndCrystal(EntityType.END_CRYSTAL, level);
        crystal.setPos((double) pos.getX() + CENTER, (double) pos.getY(), (double) pos.getZ() + CENTER);
        level.addFreshEntity(crystal);
    }
}
