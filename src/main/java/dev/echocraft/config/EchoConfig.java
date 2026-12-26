package dev.echocraft.config;

import dev.echocraft.audio.SoundCategory;
import dev.echocraft.audio.SoundKey;
import java.util.LinkedHashMap;
import java.util.Map;

public final class EchoConfig {
    public static final class SoundSettings {
        public boolean enabled = true;
        public float volume = 1.0f;
        public float pitch = 1.0f;
        public float pitchVariation = 0.05f;
        public int cooldownMs = 60;
    }

    public boolean enabled = true;
    public float masterVolume = 1.0f;
    public Map<String, Float> categoryVolume = new LinkedHashMap<>();
    public Map<String, SoundSettings> sounds = new LinkedHashMap<>();

    /** Fills missing entries and clamps out-of-range values from a hand-edited file. */
    public EchoConfig sanitize() {
        masterVolume = clamp(masterVolume, 0f, 1f, 1f);
        if (categoryVolume == null) categoryVolume = new LinkedHashMap<>();
        if (sounds == null) sounds = new LinkedHashMap<>();
        for (SoundCategory c : SoundCategory.values()) {
            Float v = categoryVolume.get(c.name());
            categoryVolume.put(c.name(), v == null ? 1f : clamp(v, 0f, 1f, 1f));
        }
        for (SoundKey key : SoundKey.values()) {
            SoundSettings s = sounds.get(key.id());
            if (s == null) {
                s = new SoundSettings();
                s.cooldownMs = key.defaultCooldownMs();
                sounds.put(key.id(), s);
            }
            s.volume = clamp(s.volume, 0f, 1f, 1f);
            s.pitch = clamp(s.pitch, 0.5f, 2f, 1f);
            s.pitchVariation = clamp(s.pitchVariation, 0f, 0.3f, 0.05f);
            s.cooldownMs = Math.max(0, Math.min(5000, s.cooldownMs));
        }
        return this;
    }

    public SoundSettings settings(SoundKey key) { return sounds.get(key.id()); }

    public float effectiveVolume(SoundKey key) {
        return masterVolume * categoryVolume.get(key.category().name()) * settings(key).volume;
    }

    private static float clamp(float v, float min, float max, float fallback) {
        return Float.isFinite(v) ? Math.max(min, Math.min(max, v)) : fallback;
    }
}
