/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Trimmed from SubLevelAssemblyHelperCoasterMixin: only the rivet rebind
 * hooks are kept; the coaster track / cart / balloon hooks were removed.
 */
package dev.ashrielv.simulatedrivets.mixin;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper.AssemblyTransform;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ashrielv.simulatedrivets.rivet.RivetAssembly;
import dev.ashrielv.simulatedrivets.rivet.RivetAssemblyMoveContext;
import dev.ashrielv.simulatedrivets.rivet.RivetDisassemblyEnforcer;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SubLevelAssemblyHelper.class)
public class SubLevelAssemblyHelperRivetMixin {
   private static final ThreadLocal<UUID> RIVET_MOVE_SOURCE_SUBLEVEL = new ThreadLocal<>();

   @Inject(method = "moveBlocks", at = @At("HEAD"))
   private static void simulatedrivets$beginRivetAssemblyMove(ServerLevel level, AssemblyTransform transform, Iterable<BlockPos> blocks, CallbackInfo ci) {
      RivetAssemblyMoveContext.begin();
      UUID sourceSubLevelId = null;

      for (BlockPos src : blocks) {
         if (src != null) {
            SubLevel sub = Sable.HELPER.getContaining(level, src);
            if (sub != null) {
               sourceSubLevelId = sub.getUniqueId();
               break;
            }
         }
      }

      RIVET_MOVE_SOURCE_SUBLEVEL.set(sourceSubLevelId);
   }

   @Inject(method = "moveBlocks", at = @At("TAIL"))
   private static void simulatedrivets$rebindRivetsAfterMove(ServerLevel level, AssemblyTransform transform, Iterable<BlockPos> blocks, CallbackInfo ci) {
      try {
         RivetAssembly.onHostBlocksMoved(level, transform, blocks, RIVET_MOVE_SOURCE_SUBLEVEL.get());
         RivetDisassemblyEnforcer.cleanupRivetBlocksAfterMove(level, transform, blocks);
      } finally {
         RIVET_MOVE_SOURCE_SUBLEVEL.remove();
         RivetAssemblyMoveContext.end();
      }
   }
}
