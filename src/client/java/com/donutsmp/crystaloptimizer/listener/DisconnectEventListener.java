package com.donutsmp.crystaloptimizer.listener;

import com.donutsmp.crystaloptimizer.DonutSmpCrystalOptimizer;
import com.donutsmp.crystaloptimizer.cache.OptOutCache;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

public final class DisconnectEventListener implements ClientPlayConnectionEvents.Disconnect {
    private final OptOutCache optOutCache = DonutSmpCrystalOptimizer.getInstance().getOptOutCache();

    @Override
    public void onPlayDisconnect(ClientPacketListener handler, Minecraft client) {
        this.optOutCache.clearCurrentSession();
    }
}
