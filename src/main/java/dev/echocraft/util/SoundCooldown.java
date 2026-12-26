package dev.echocraft.util;

import java.util.HashMap;
import java.util.Map;

/** Not thread safe: use from the client thread only. */
public final class SoundCooldown<K> {
    private final Map<K, Long> lastPlayed = new HashMap<>();

    public boolean tryAcquire(K key, long nowMs, int cooldownMs) {
        Long last = lastPlayed.get(key);
        if (last != null && nowMs - last < cooldownMs) return false;
        lastPlayed.put(key, nowMs);
        return true;
    }

    public void clear() { lastPlayed.clear(); }
}
