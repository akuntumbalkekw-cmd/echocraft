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
    MACE_SMASH(SoundCategory.COMBAT, 150);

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
