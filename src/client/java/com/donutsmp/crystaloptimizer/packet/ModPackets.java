package com.donutsmp.crystaloptimizer.packet;

import net.minecraft.resources.Identifier;

public final class ModPackets {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("donutsmp_crystal_optimizer", path);
    }
}
