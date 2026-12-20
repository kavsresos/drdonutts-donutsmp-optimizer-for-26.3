package com.donutsmp.crystaloptimizer;

import com.donutsmp.crystaloptimizer.cache.OptOutCache;
import com.donutsmp.crystaloptimizer.cache.PlacementCache;
import com.donutsmp.crystaloptimizer.listener.ConnectEventListener;
import com.donutsmp.crystaloptimizer.listener.CrystalPlacementPrevalidator;
import com.donutsmp.crystaloptimizer.listener.DisconnectEventListener;
import com.donutsmp.crystaloptimizer.listener.OptOutPacketListener;
import com.donutsmp.crystaloptimizer.packet.impl.OptOutAckPacket;
import com.donutsmp.crystaloptimizer.packet.impl.OptOutPacket;
import com.donutsmp.crystaloptimizer.packet.impl.VersionPacket;
import com.donutsmp.crystaloptimizer.util.Logger;
import com.donutsmp.crystaloptimizer.util.VersionUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class DonutSmpCrystalOptimizer implements ClientModInitializer {
    public static final String MOD_ID = "donutsmp_crystal_optimizer";
    public static final Component PREFIX = Component.literal("[").withStyle(ChatFormatting.GRAY)
            .append(Component.literal("DonutSMP Crystal Optimizer").withStyle(ChatFormatting.AQUA))
            .append(Component.literal("] ").withStyle(ChatFormatting.GRAY));

    private static DonutSmpCrystalOptimizer instance;
    private static Logger logger;

    private final OptOutCache optOutCache;
    private final PlacementCache placementCache;
    private VersionPacket versionPacket;

    public DonutSmpCrystalOptimizer() {
        instance = this;
        logger = new Logger();
        this.optOutCache = new OptOutCache();
        this.placementCache = new PlacementCache();
    }

    @Override
    public void onInitializeClient() {
        this.versionPacket = VersionUtil.createVersionPacket();

        PayloadTypeRegistry.clientboundConfiguration().register(OptOutPacket.TYPE, OptOutPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OptOutPacket.TYPE, OptOutPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OptOutAckPacket.TYPE, OptOutAckPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(VersionPacket.TYPE, VersionPacket.STREAM_CODEC);

        ClientPlayConnectionEvents.JOIN.register(new ConnectEventListener());
        ClientPlayConnectionEvents.DISCONNECT.register(new DisconnectEventListener());
        OptOutPacketListener.register();

        CrystalPlacementPrevalidator prevalidator = new CrystalPlacementPrevalidator(this.placementCache);
        ClientTickEvents.END_CLIENT_TICK.register(prevalidator::tick);

        logger.info("Mod initialized");
    }

    public static DonutSmpCrystalOptimizer getInstance() { return instance; }
    public static Logger getLogger() { return logger; }
    public OptOutCache getOptOutCache() { return this.optOutCache; }
    public PlacementCache getPlacementCache() { return this.placementCache; }
    public VersionPacket getVersionPacket() { return this.versionPacket; }
}
