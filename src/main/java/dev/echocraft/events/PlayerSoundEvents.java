package dev.echocraft.events;

import dev.echocraft.EchoCraft;
import dev.echocraft.audio.SoundKey;
import dev.echocraft.util.HotbarDirection;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;

/** Hotbar, screen and jump state is read once per tick, so no mixin is needed. */
public final class PlayerSoundEvents {
    private static LocalPlayer trackedPlayer;
    private static int lastSlot;
    private static boolean inventoryOpen;
    private static boolean containerOpen;
    private static boolean wasOnGround;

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
        boolean container = !open && client.screen instanceof AbstractContainerScreen<?>;
        boolean onGround = player.onGround();

        // A new player object means join, respawn or dimension change: resync silently.
        if (player == trackedPlayer) {
            if (slot != lastSlot) {
                EchoCraft.sounds().playUi(HotbarDirection.isRight(lastSlot, slot)
                        ? SoundKey.HOTBAR_RIGHT : SoundKey.HOTBAR_LEFT);
            }
            if (open != inventoryOpen) {
                EchoCraft.sounds().playUi(open ? SoundKey.INVENTORY_OPEN : SoundKey.INVENTORY_CLOSE);
            }
            if (containerOpen && !container) {
                EchoCraft.sounds().playUi(SoundKey.CONTAINER_CLOSE);
            }
            if (wasOnGround && !onGround && client.options.keyJump.isDown()
                    && player.getDeltaMovement().y > 0.2
                    && !player.getAbilities().flying && !player.isInWater()) {
                EchoCraft.sounds().playAt(SoundKey.JUMP, player);
            }
        }
        trackedPlayer = player;
        lastSlot = slot;
        inventoryOpen = open;
        containerOpen = container;
        wasOnGround = onGround;
    }
}
