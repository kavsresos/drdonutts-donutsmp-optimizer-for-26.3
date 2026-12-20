package com.donutsmp.crystaloptimizer.util;

import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public class ConnectionUtil {
    @Nullable
    public static String currentServerKey(Minecraft client) {
        if (client.getCurrentServer() == null) {
            return null;
        }
        return client.getCurrentServer().ip;
    }
}
