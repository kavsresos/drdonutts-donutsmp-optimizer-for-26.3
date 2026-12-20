package com.donutsmp.crystaloptimizer.listener;

import com.donutsmp.crystaloptimizer.DonutSmpCrystalOptimizer;
import com.donutsmp.crystaloptimizer.cache.OptOutCache;
import com.donutsmp.crystaloptimizer.util.ConnectionUtil;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

public final class ConnectEventListener implements ClientPlayConnectionEvents.Join {
    private final OptOutCache optOutCache = DonutSmpCrystalOptimizer.getInstance().getOptOutCache();

    @Override
    public void onPlayReady(ClientPacketListener handler, PacketSender sender, Minecraft client) {
        if (client.isLocalServer()) {
            return;
        }
        sender.sendPacket(DonutSmpCrystalOptimizer.getInstance().getVersionPacket());
        String key = ConnectionUtil.currentServerKey(client);
        boolean shouldOptOut = this.optOutCache.isServerOptedOut(key);
        if (shouldOptOut) {
            this.optOutCache.setOptedOut(true);
        }
    }
}
