package dev.echocraft.util;

import dev.echocraft.audio.SoundKey;

/** Picks the right-click sound from a block's registry path, such as "oak_door". */
public final class BlockSounds {
    private BlockSounds() {}

    /** Returns null for blocks that have no interaction. */
    public static SoundKey forBlock(String id) {
        if (id.equals("ender_chest")) return SoundKey.USE_ENDER_CHEST;
        if (id.endsWith("chest")) return SoundKey.USE_CHEST;
        if (id.endsWith("shulker_box")) return SoundKey.USE_SHULKER;
        if (id.endsWith("anvil")) return SoundKey.USE_ANVIL;
        // Iron doors and trapdoors cannot be opened by hand.
        if (id.equals("iron_door") || id.equals("iron_trapdoor")) return null;
        if (id.endsWith("_door") || id.endsWith("trapdoor") || id.endsWith("fence_gate")) return SoundKey.USE_DOOR;
        if (id.equals("lever") || id.endsWith("_button")) return SoundKey.USE_SWITCH;
        if (id.endsWith("_bed") || id.endsWith("_sign")) return SoundKey.USE_OTHER;
        return switch (id) {
            case "crafting_table", "crafter" -> SoundKey.USE_CRAFTING;
            case "barrel" -> SoundKey.USE_BARREL;
            case "enchanting_table" -> SoundKey.USE_ENCHANTING;
            case "furnace", "blast_furnace", "smoker" -> SoundKey.USE_FURNACE;
            case "grindstone", "smithing_table", "stonecutter", "loom", "cartography_table" -> SoundKey.USE_WORKSTATION;
            case "hopper", "dispenser", "dropper", "brewing_stand", "beacon" -> SoundKey.USE_MACHINE;
            case "bell", "note_block", "jukebox", "lectern", "repeater", "comparator", "daylight_detector", "cake" -> SoundKey.USE_OTHER;
            default -> null;
        };
    }
}
