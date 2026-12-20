package com.donutsmp.crystaloptimizer.handler;

import com.donutsmp.crystaloptimizer.cache.PlacementCache;
import com.donutsmp.crystaloptimizer.util.CrystalSpawnHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class UseItemOnHandler {
    private final Minecraft client;
    private final PlacementCache placementCache;

    public UseItemOnHandler(Minecraft client, PlacementCache placementCache) {
        this.client = client;
        this.placementCache = placementCache;
    }

    public void onUseItemOn(ServerboundUseItemOnPacket packet) {
        LocalPlayer player = this.client.player;
        ClientLevel level = this.client.level;
        if (player == null || level == null) {
            return;
        }
        InteractionHand hand = packet.getHand();
        ItemStack stack = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
        if (!(stack.getItem() instanceof EndCrystalItem)) {
            return;
        }
        BlockHitResult hit = packet.getHitResult();
        BlockPos blockPos = hit.getBlockPos();
        if (!this.placementCache.isValid(blockPos)) {
            if (!isValidCrystalBlock(level, blockPos)) {
                return;
            }
            BlockPos crystalPos = blockPos.above();
            if (!canPlaceCrystalAt(level, crystalPos)) {
                return;
            }
            this.placementCache.addValid(blockPos);
        }
        CrystalSpawnHelper.spawnAt(level, blockPos.above());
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
