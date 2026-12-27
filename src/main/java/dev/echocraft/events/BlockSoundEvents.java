package dev.echocraft.events;

import dev.echocraft.EchoCraft;
import dev.echocraft.audio.SoundKey;
import dev.echocraft.util.BlockSounds;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;

public final class BlockSoundEvents {
    private BlockSoundEvents() {}

    public static void register() {
        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) ->
                EchoCraft.sounds().playAt(SoundKey.BLOCK_BREAK, pos));

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            // Singleplayer also runs this on the server thread: only the client call counts.
            if (world.isClientSide() && player == Minecraft.getInstance().player
                    && hand == InteractionHand.MAIN_HAND && !player.isSpectator()) {
                // Sneaking with an item in hand uses the item, not the block.
                boolean holding = !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
                if (!(player.isSecondaryUseActive() && holding)) {
                    BlockPos pos = hitResult.getBlockPos();
                    SoundKey key = BlockSounds.forBlock(
                            BuiltInRegistries.BLOCK.getKey(world.getBlockState(pos).getBlock()).getPath());
                    if (key != null) EchoCraft.sounds().playAt(key, pos);
                }
            }
            return InteractionResult.PASS;
        });
    }

    public static void onPlace(BlockPlaceContext context) {
        if (!context.getLevel().isClientSide()) return;
        if (context.getPlayer() != Minecraft.getInstance().player) return;
        EchoCraft.sounds().playAt(SoundKey.BLOCK_PLACE, context.getClickedPos());
    }
}
