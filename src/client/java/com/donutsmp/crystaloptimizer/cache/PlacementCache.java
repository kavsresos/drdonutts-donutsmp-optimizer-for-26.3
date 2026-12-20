package com.donutsmp.crystaloptimizer.cache;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;

public class PlacementCache {
    private static final long TTL_MS = 2000L;
    private static final int MAX_ENTRIES = 64;
    private final Map<BlockPos, Long> cache = new HashMap<>();
    private long lastPrune = System.currentTimeMillis();

    public boolean isValid(BlockPos blockPos) {
        Long ts = this.cache.get(blockPos);
        if (ts == null) {
            return false;
        }
        if (System.currentTimeMillis() - ts > TTL_MS) {
            this.cache.remove(blockPos);
            return false;
        }
        return true;
    }

    public void addValid(BlockPos blockPos) {
        this.pruneIfNeeded();
        if (this.cache.size() >= MAX_ENTRIES) {
            long now = System.currentTimeMillis();
            this.cache.entrySet().removeIf(e -> now - e.getValue() > TTL_MS);
        }
        this.cache.put(blockPos.immutable(), System.currentTimeMillis());
    }

    private void pruneIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - this.lastPrune < 500L) {
            return;
        }
        this.lastPrune = now;
        this.cache.entrySet().removeIf(e -> now - e.getValue() > TTL_MS);
    }
}
