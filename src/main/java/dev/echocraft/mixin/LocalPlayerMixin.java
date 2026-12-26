package dev.echocraft.mixin;

import dev.echocraft.events.ItemSoundEvents;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Needed because there is no Fabric event for dropping the held item with Q. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "drop", at = @At("RETURN"))
    private void echocraft$drop(boolean wholeStack, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            ItemSoundEvents.onDrop(wholeStack);
        }
    }
}
