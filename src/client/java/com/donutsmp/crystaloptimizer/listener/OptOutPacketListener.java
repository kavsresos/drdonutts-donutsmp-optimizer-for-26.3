package com.donutsmp.crystaloptimizer.listener;

import com.donutsmp.crystaloptimizer.DonutSmpCrystalOptimizer;
import com.donutsmp.crystaloptimizer.cache.OptOutCache;
import com.donutsmp.crystaloptimizer.packet.impl.OptOutAckPacket;
import com.donutsmp.crystaloptimizer.packet.impl.OptOutPacket;
import com.donutsmp.crystaloptimizer.util.ConnectionUtil;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class OptOutPacketListener {
    private OptOutPacketListener() {
    }

    private static Component optimizerDisabledMessage() {
        MutableComponent hover = Component.empty()
                .append(Component.literal("Why is this disabled?\n").withStyle(ChatFormatting.AQUA))
                .append(Component.literal("\u2022 This server has requested DonutSMP Crystal Optimizer to be disabled.\n").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("\u2022 This may be to enforce server rules or avoid compatibility issues.\n").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("\nThis only applies while you are connected to this server.").withStyle(ChatFormatting.DARK_GRAY));
        Style hoverStyle = Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(hover));
        MutableComponent message = Component.literal("Optimizer disabled on this server.")
                .setStyle(hoverStyle.applyFormat(ChatFormatting.RED));
        return DonutSmpCrystalOptimizer.PREFIX.copy().setStyle(hoverStyle).append(message);
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(OptOutPacket.TYPE, (payload, context) -> {
            Minecraft client = context.client();
            OptOutCache cache = DonutSmpCrystalOptimizer.getInstance().getOptOutCache();
            String key = ConnectionUtil.currentServerKey(client);
            if (key != null) {
                cache.markOptedOut(key);
            } else {
                cache.setOptedOut(true);
            }
            if (!cache.hasNotified(key)) {
                CompletableFuture.delayedExecutor(2L, TimeUnit.SECONDS, Util.backgroundExecutor()).execute(() -> client.execute(() -> {
                    if (client.player == null) {
                        return;
                    }
                    if (cache.hasNotified(key)) {
                        return;
                    }
                    cache.markNotified(key);
                    client.player.displayClientMessage(optimizerDisabledMessage(), false);
                }));
            }
            ClientPlayNetworking.send(OptOutAckPacket.INSTANCE);
        });
    }
}
