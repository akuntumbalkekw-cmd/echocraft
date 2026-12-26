package dev.echocraft.events;

import dev.echocraft.EchoCraft;
import dev.echocraft.audio.SoundKey;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;

public final class ItemSoundEvents {
    private ItemSoundEvents() {}

    public static void onDrop(boolean wholeStack) {
        EchoCraft.sounds().playUi(wholeStack ? SoundKey.ITEM_DROP_STACK : SoundKey.ITEM_DROP);
    }

    /** The packet also covers arrows and XP orbs, so only item entities are accepted. */
    public static void onTake(ClientboundTakeItemEntityPacket packet) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        if (packet.getPlayerId() == client.player.getId()
                && client.level.getEntity(packet.getItemId()) instanceof ItemEntity) {
            EchoCraft.sounds().playUi(SoundKey.ITEM_PICKUP);
        }
    }
}
