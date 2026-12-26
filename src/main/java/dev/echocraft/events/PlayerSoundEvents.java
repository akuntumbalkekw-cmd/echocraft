package dev.echocraft.events;

import dev.echocraft.EchoCraft;
import dev.echocraft.audio.SoundKey;
import dev.echocraft.util.HotbarDirection;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;

/** Hotbar and inventory state is read once per tick, so no mixin is needed. */
public final class PlayerSoundEvents {
    private static LocalPlayer trackedPlayer;
    private static int lastSlot;
    private static boolean inventoryOpen;

    private PlayerSoundEvents() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PlayerSoundEvents::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(() -> {
                    trackedPlayer = null;
                    EchoCraft.sounds().reset();
                }));
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            trackedPlayer = null;
            return;
        }
        int slot = player.getInventory().getSelectedSlot();
        boolean open = client.screen instanceof InventoryScreen
                || client.screen instanceof CreativeModeInventoryScreen;

        // A new player object means join, respawn or dimension change: resync silently.
        if (player == trackedPlayer) {
            if (slot != lastSlot) {
                EchoCraft.sounds().playUi(HotbarDirection.isRight(lastSlot, slot)
                        ? SoundKey.HOTBAR_RIGHT : SoundKey.HOTBAR_LEFT);
            }
            if (open != inventoryOpen) {
                EchoCraft.sounds().playUi(open ? SoundKey.INVENTORY_OPEN : SoundKey.INVENTORY_CLOSE);
            }
        }
        trackedPlayer = player;
        lastSlot = slot;
        inventoryOpen = open;
    }
}
