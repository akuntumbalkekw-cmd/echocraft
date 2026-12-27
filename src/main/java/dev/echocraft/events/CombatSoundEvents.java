package dev.echocraft.events;

import dev.echocraft.EchoCraft;
import dev.echocraft.audio.SoundKey;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CombatSoundEvents {
    private CombatSoundEvents() {}

    /** Living targets: only server-confirmed damage, so misses and blocked hits are silent. */
    public static void onDamage(ClientboundDamageEventPacket packet) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        int self = client.player.getId();
        // Melee only: cause and direct source are both the local player.
        if (packet.sourceCauseId() != self || packet.sourceDirectId() != self
                || packet.entityId() == self) return;
        Entity target = client.level.getEntity(packet.entityId());
        if (target == null) return;
        playHit(client, target, packet.sourceType().is(DamageTypes.MACE_SMASH));
    }

    /** Armor stands, boats, minecarts and end crystals never send a damage packet. */
    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            Minecraft client = Minecraft.getInstance();
            if (world.isClientSide() && player == client.player && !player.isSpectator()
                    && (!(entity instanceof LivingEntity) || entity.getType() == EntityType.ARMOR_STAND)) {
                playHit(client, entity, false);
            }
            return InteractionResult.PASS;
        });
    }

    private static void playHit(Minecraft client, Entity target, boolean smash) {
        // The weapon is the one held when the confirmation arrives (one round trip later).
        ItemStack weapon = client.player.getMainHandItem();
        boolean isPlayer = target instanceof Player;
        SoundKey key;
        if (smash) {
            key = SoundKey.MACE_SMASH;
        } else if (weapon.is(Items.MACE)) {
            key = isPlayer ? SoundKey.MACE_HIT_PLAYER : SoundKey.MACE_HIT_MOB;
        } else if (weapon.is(ItemTags.SWORDS)) {
            key = isPlayer ? SoundKey.SWORD_HIT_PLAYER : SoundKey.SWORD_HIT_MOB;
        } else if (weapon.is(ItemTags.AXES)) {
            key = isPlayer ? SoundKey.AXE_HIT_PLAYER : SoundKey.AXE_HIT_MOB;
        } else {
            key = SoundKey.HAND_HIT;
        }
        EchoCraft.sounds().playAt(key, target);
    }
}
