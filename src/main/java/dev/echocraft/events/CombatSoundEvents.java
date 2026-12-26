package dev.echocraft.events;

import dev.echocraft.EchoCraft;
import dev.echocraft.audio.SoundKey;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CombatSoundEvents {
    private CombatSoundEvents() {}

    /** Called only for damage confirmed by the server, so misses and blocked hits are silent. */
    public static void onDamage(ClientboundDamageEventPacket packet) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        int self = client.player.getId();
        // Melee only: cause and direct source are both the local player.
        if (packet.sourceCauseId() != self || packet.sourceDirectId() != self
                || packet.entityId() == self) return;
        Entity target = client.level.getEntity(packet.entityId());
        if (target == null) return;

        // The weapon is the one held when the confirmation arrives (one round trip later).
        ItemStack weapon = client.player.getMainHandItem();
        boolean isPlayer = target instanceof Player;
        SoundKey key;
        if (packet.sourceType().is(DamageTypes.MACE_SMASH)) {
            key = SoundKey.MACE_SMASH;
        } else if (weapon.is(Items.MACE)) {
            key = isPlayer ? SoundKey.MACE_HIT_PLAYER : SoundKey.MACE_HIT_MOB;
        } else if (weapon.is(ItemTags.SWORDS)) {
            key = isPlayer ? SoundKey.SWORD_HIT_PLAYER : SoundKey.SWORD_HIT_MOB;
        } else if (weapon.is(ItemTags.AXES)) {
            key = isPlayer ? SoundKey.AXE_HIT_PLAYER : SoundKey.AXE_HIT_MOB;
        } else {
            return;
        }
        EchoCraft.sounds().playAt(key, target);
    }
}
