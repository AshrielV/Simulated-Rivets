/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.mixin;

import dev.ryanhcode.sable.sublevel.render.vanilla.SingleBlockSubLevelWrapper;
import dev.ashrielv.simulatedrivets.client.rivet.RivetSubLevelRenderLight;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SingleBlockSubLevelWrapper.class)
public abstract class SingleBlockSubLevelWrapperRivetMixin {
   @Shadow
   private ClientLevel level;

   @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
   private void simulatedrivets$rivetBrightness(LightLayer lightLayer, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
      BlockPos sample = RivetSubLevelRenderLight.probePos();
      if (sample != null && this.level != null) {
         cir.setReturnValue(this.level.getBrightness(lightLayer, sample));
      }
   }

   @Inject(method = "getRawBrightness", at = @At("HEAD"), cancellable = true)
   private void simulatedrivets$rivetRawBrightness(BlockPos pos, int ambientDarkness, CallbackInfoReturnable<Integer> cir) {
      BlockPos sample = RivetSubLevelRenderLight.probePos();
      if (sample != null && this.level != null) {
         cir.setReturnValue(this.level.getLightEngine().getRawBrightness(sample, ambientDarkness));
      }
   }
}
