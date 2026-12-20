package com.donutsmp.crystaloptimizer.mixin;

import com.donutsmp.crystaloptimizer.DonutSmpCrystalOptimizer;
import com.donutsmp.crystaloptimizer.cache.OptOutCache;
import com.donutsmp.crystaloptimizer.handler.InteractHandler;
import com.donutsmp.crystaloptimizer.handler.UseItemOnHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class ClientConnectionMixin {
    @Unique
    private OptOutCache optOutCache;
    @Unique
    private InteractHandler cachedHandler;
    @Unique
    private UseItemOnHandler useItemOnHandler;

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
    private void onPacketSend(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ServerboundAttackPacket) {
            if (this.optOutCache == null) {
                this.optOutCache = DonutSmpCrystalOptimizer.getInstance().getOptOutCache();
            }
            if (this.optOutCache.isOptedOut()) {
                return;
            }
            if (this.cachedHandler == null) {
                this.cachedHandler = new InteractHandler(Minecraft.getInstance());
            }
            this.cachedHandler.onAttack();
        } else if (packet instanceof ServerboundUseItemOnPacket useItemOnPacket) {
            if (this.optOutCache == null) {
                this.optOutCache = DonutSmpCrystalOptimizer.getInstance().getOptOutCache();
            }
            if (this.optOutCache.isOptedOut()) {
                return;
            }
            if (this.useItemOnHandler == null) {
                this.useItemOnHandler = new UseItemOnHandler(Minecraft.getInstance(), DonutSmpCrystalOptimizer.getInstance().getPlacementCache());
            }
            this.useItemOnHandler.onUseItemOn(useItemOnPacket);
        }
    }
}
