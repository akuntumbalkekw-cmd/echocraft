package dev.echocraft.audio;

import dev.echocraft.config.EchoConfig;
import dev.echocraft.util.SoundCooldown;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

/**
 * Plays sounds through the vanilla sound manager. Sound events are deliberately not put in
 * the game registry: playback is local, so nothing has to be known by the server.
 */
public final class SoundPlayer {
    private final EchoConfig config;
    private final SoundCooldown<SoundKey> cooldown = new SoundCooldown<>();
    private final Map<SoundKey, SoundEvent> events = new EnumMap<>(SoundKey.class);
    private final RandomSource random = RandomSource.create();

    public SoundPlayer(EchoConfig config) {
        this.config = config;
        for (SoundKey key : SoundKey.values()) {
            events.put(key, SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath("echocraft", key.id())));
        }
    }

    /** Non-positional sound for the local player's own interface actions. */
    public void playUi(SoundKey key) {
        if (!canPlay(key)) return;
        play(SimpleSoundInstance.forUI(events.get(key), pitch(key), config.effectiveVolume(key)));
    }

    /** Positional sound with vanilla distance attenuation. */
    public void playAt(SoundKey key, Entity at) {
        playAt(key, SoundSource.PLAYERS, at.getX(), at.getY(), at.getZ());
    }

    public void playAt(SoundKey key, BlockPos pos) {
        playAt(key, SoundSource.BLOCKS, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    private void playAt(SoundKey key, SoundSource source, double x, double y, double z) {
        if (!canPlay(key)) return;
        play(new SimpleSoundInstance(events.get(key), source,
                config.effectiveVolume(key), pitch(key), random, x, y, z));
    }

    public void reset() { cooldown.clear(); }

    private boolean canPlay(SoundKey key) {
        return config.enabled
                && config.settings(key).enabled
                && config.effectiveVolume(key) > 0f
                && cooldown.tryAcquire(key, System.nanoTime() / 1_000_000L, config.settings(key).cooldownMs);
    }

    private float pitch(SoundKey key) {
        EchoConfig.SoundSettings s = config.settings(key);
        return s.pitch + (random.nextFloat() * 2f - 1f) * s.pitchVariation;
    }

    private static void play(SoundInstance instance) {
        Minecraft.getInstance().getSoundManager().play(instance);
    }
}
