package com.donutsmp.crystaloptimizer.listener;

import com.donutsmp.crystaloptimizer.cache.PlacementCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class CrystalPlacementPrevalidator {
    private final PlacementCache placementCache;

    public CrystalPlacementPrevalidator(PlacementCache placementCache) {
        this.placementCache = placementCache;
    }

    public void tick(Minecraft client) {
        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        if (player == null || level == null) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof EndCrystalItem) && !(player.getOffhandItem().getItem() instanceof EndCrystalItem)) {
            return;
        }
        HitResult hit = client.hitResult;
        if (!(hit instanceof BlockHitResult blockHit)) {
            return;
        }
        BlockPos blockPos = blockHit.getBlockPos();
        if (!isValidCrystalBlock(level, blockPos)) {
            return;
        }
        BlockPos crystalPos = blockPos.above();
        if (!canPlaceCrystalAt(level, crystalPos)) {
            return;
        }
        this.placementCache.addValid(blockPos);
    }

    private static boolean isValidCrystalBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK);
    }

    private static boolean canPlaceCrystalAt(Level level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        return level.getBlockState(pos).isAir() && level.getBlockState(abovePos).isAir();
    }
}
