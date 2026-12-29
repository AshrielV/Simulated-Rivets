/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.mixin;

import dev.ashrielv.simulatedrivets.rivet.RivetAssemblyMoveContext;
import dev.ashrielv.simulatedrivets.rivet.RivetHostIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class LevelChunkRivetHostMixin {
   @Shadow
   @Final
   Level level;

   @Inject(method = "setBlockState", at = @At("RETURN"))
   private void simulatedrivets$breakRivetsWhenHostCleared(BlockPos pos, BlockState state, boolean isMoving, CallbackInfoReturnable<BlockState> cir) {
      if (!this.level.isClientSide() && this.level instanceof ServerLevel serverLevel) {
         if (!RivetAssemblyMoveContext.isActive()) {
            BlockState previous = (BlockState)cir.getReturnValue();
            if (previous != null && !previous.isAir() && state.isAir()) {
               RivetHostIndex.get(serverLevel).breakRivetsOnHostCell(serverLevel, pos);
            }
         }
      }
   }
}
