package dev.echocraft.mixin;

import dev.echocraft.events.CombatSoundEvents;
import dev.echocraft.events.ItemSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Needed because Fabric API has no client event for server-confirmed damage or item pickup.
 * Read-only: nothing is cancelled, changed or sent.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    // TAIL is only reached on the client thread: the network-thread call exits earlier.
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void echocraft$damage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        CombatSoundEvents.onDamage(packet);
    }

    // HEAD, because the item entity is removed inside the method. Skip the network-thread call.
    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void echocraft$take(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) {
            ItemSoundEvents.onTake(packet);
        }
    }
}
