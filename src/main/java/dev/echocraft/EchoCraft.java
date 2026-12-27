package dev.echocraft;

import dev.echocraft.audio.SoundPlayer;
import dev.echocraft.config.ConfigManager;
import dev.echocraft.events.BlockSoundEvents;
import dev.echocraft.events.CombatSoundEvents;
import dev.echocraft.events.PlayerSoundEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class EchoCraft implements ClientModInitializer {
    private static SoundPlayer sounds;

    @Override
    public void onInitializeClient() {
        sounds = new SoundPlayer(ConfigManager.load(
                FabricLoader.getInstance().getConfigDir().resolve("echocraft.json")));
        PlayerSoundEvents.register();
        CombatSoundEvents.register();
        BlockSoundEvents.register();
    }

    public static SoundPlayer sounds() { return sounds; }
}
