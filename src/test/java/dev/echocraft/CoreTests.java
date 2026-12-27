package dev.echocraft;

import dev.echocraft.audio.SoundKey;
import dev.echocraft.config.ConfigManager;
import dev.echocraft.config.EchoConfig;
import dev.echocraft.util.BlockSounds;
import dev.echocraft.util.HotbarDirection;
import dev.echocraft.util.SoundCooldown;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CoreTests {
    private static int passed;

    public static void main(String[] args) throws Exception {
        SoundCooldown<String> cd = new SoundCooldown<>();
        check(cd.tryAcquire("a", 1000, 60), "first play");
        check(!cd.tryAcquire("a", 1059, 60), "blocked inside cooldown");
        check(cd.tryAcquire("b", 1001, 60), "keys are independent");
        check(cd.tryAcquire("a", 1060, 60), "allowed after cooldown");
        cd.clear();
        check(cd.tryAcquire("a", 1061, 60), "clear resets");

        check(HotbarDirection.isRight(0, 1), "right");
        check(!HotbarDirection.isRight(1, 0), "left");
        check(HotbarDirection.isRight(8, 0), "wrap right");
        check(!HotbarDirection.isRight(0, 8), "wrap left");

        Path dir = Files.createTempDirectory("echo");
        Path file = dir.resolve("echocraft.json");
        EchoConfig config = ConfigManager.load(file);
        check(Files.exists(file), "default file written");
        check(config.sounds.size() == SoundKey.values().length, "all sounds present");
        config.masterVolume = 0.5f;
        ConfigManager.save(file, config);
        check(ConfigManager.load(file).masterVolume == 0.5f, "persisted");
        Files.writeString(file, "{\"masterVolume\": 9, \"sounds\": null}");
        EchoConfig fixed = ConfigManager.load(file);
        check(fixed.masterVolume == 1f && fixed.settings(SoundKey.MACE_SMASH) != null, "sanitized");
        Files.writeString(file, "{broken");
        check(ConfigManager.load(file).enabled, "broken file gives defaults");
        check(Files.exists(dir.resolve("echocraft.json.bak")), "broken file backed up");

        check(BlockSounds.forBlock("chest") == SoundKey.USE_CHEST, "chest");
        check(BlockSounds.forBlock("waxed_copper_chest") == SoundKey.USE_CHEST, "copper chest");
        check(BlockSounds.forBlock("ender_chest") == SoundKey.USE_ENDER_CHEST, "ender chest");
        check(BlockSounds.forBlock("chipped_anvil") == SoundKey.USE_ANVIL, "anvil");
        check(BlockSounds.forBlock("blast_furnace") == SoundKey.USE_FURNACE, "furnace");
        check(BlockSounds.forBlock("oak_trapdoor") == SoundKey.USE_DOOR, "trapdoor");
        check(BlockSounds.forBlock("iron_door") == null, "iron door");
        check(BlockSounds.forBlock("stone") == null, "stone");
        check(BlockSounds.forBlock("bedrock") == null, "bedrock is not a bed");

        System.out.println(passed + " checks passed");
    }

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        passed++;
    }
}
