package dev.echocraft.audio;

/** Every EchoCraft sound. The id matches the entry in sounds.json and the config file. */
public enum SoundKey {
    HOTBAR_LEFT(SoundCategory.INTERACTION, 40),
    HOTBAR_RIGHT(SoundCategory.INTERACTION, 40),
    INVENTORY_OPEN(SoundCategory.INTERACTION, 120),
    INVENTORY_CLOSE(SoundCategory.INTERACTION, 120),
    ITEM_DROP(SoundCategory.INTERACTION, 60),
    ITEM_DROP_STACK(SoundCategory.INTERACTION, 120),
    ITEM_PICKUP(SoundCategory.INTERACTION, 80),
    SWORD_HIT_PLAYER(SoundCategory.COMBAT, 60),
    SWORD_HIT_MOB(SoundCategory.COMBAT, 60),
    AXE_HIT_PLAYER(SoundCategory.COMBAT, 60),
    AXE_HIT_MOB(SoundCategory.COMBAT, 60),
    MACE_HIT_PLAYER(SoundCategory.COMBAT, 60),
    MACE_HIT_MOB(SoundCategory.COMBAT, 60),
    MACE_SMASH(SoundCategory.COMBAT, 150),
    HAND_HIT(SoundCategory.COMBAT, 60),
    JUMP(SoundCategory.MOVEMENT, 150),
    BLOCK_PLACE(SoundCategory.BLOCKS, 60),
    BLOCK_BREAK(SoundCategory.BLOCKS, 60),
    USE_CRAFTING(SoundCategory.BLOCKS, 150),
    USE_CHEST(SoundCategory.BLOCKS, 150),
    USE_ENDER_CHEST(SoundCategory.BLOCKS, 150),
    USE_BARREL(SoundCategory.BLOCKS, 150),
    USE_SHULKER(SoundCategory.BLOCKS, 150),
    USE_ANVIL(SoundCategory.BLOCKS, 150),
    USE_ENCHANTING(SoundCategory.BLOCKS, 150),
    USE_FURNACE(SoundCategory.BLOCKS, 150),
    USE_DOOR(SoundCategory.BLOCKS, 120),
    USE_SWITCH(SoundCategory.BLOCKS, 80),
    USE_WORKSTATION(SoundCategory.BLOCKS, 150),
    USE_MACHINE(SoundCategory.BLOCKS, 150),
    USE_OTHER(SoundCategory.BLOCKS, 150),
    CONTAINER_CLOSE(SoundCategory.BLOCKS, 150);

    private final SoundCategory category;
    private final int defaultCooldownMs;

    SoundKey(SoundCategory category, int defaultCooldownMs) {
        this.category = category;
        this.defaultCooldownMs = defaultCooldownMs;
    }

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public SoundCategory category() { return category; }
    public int defaultCooldownMs() { return defaultCooldownMs; }
}
