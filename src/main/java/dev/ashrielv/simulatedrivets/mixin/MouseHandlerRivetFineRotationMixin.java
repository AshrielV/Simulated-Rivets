/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.ashrielv.simulatedrivets.client.item.RivetPlacementOutlineClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerRivetFineRotationMixin {
   @Inject(
      method = "turnPlayer",
      cancellable = true,
      at = @At(value = "INVOKE", shift = Shift.BEFORE, target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V")
   )
   private void simulatedrivets$rivetFineRotationMouse(
      double movementTime, CallbackInfo ci, @Local(ordinal = 4) double yawDelta, @Local(ordinal = 5) double pitchDelta, @Local(ordinal = 0) int invertY
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.player.isSpectator() && mc.screen == null) {
         if (RivetPlacementOutlineClient.onFineRotationMouseMove(yawDelta, pitchDelta * invertY)) {
            ci.cancel();
         }
      }
   }
}
