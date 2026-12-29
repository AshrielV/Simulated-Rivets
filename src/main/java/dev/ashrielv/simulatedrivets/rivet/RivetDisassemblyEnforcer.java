/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.rivet;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper.AssemblyTransform;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.neoforge.event.ForgeSablePrePhysicsTickEvent;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.plot.EmbeddedPlotLevelAccessor;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ashrielv.simulatedrivets.SimulatedRivetsBlocks;
import dev.ashrielv.simulatedrivets.rivet.RivetPlotScan;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class RivetDisassemblyEnforcer {
   private RivetDisassemblyEnforcer() {
   }

   public static void onPrePhysicsTick(ForgeSablePrePhysicsTickEvent event) {
      ServerLevel level = event.getPhysicsSystem().getLevel();
      if (SubLevelContainer.getContainer(level) instanceof ServerSubLevelContainer) {
         if (RivetPlotMembership.beginEnforcePass(level)) {
            for (ServerSubLevel sub : RivetPlotMembership.rivetsAndDirty(level)) {
               if (sub.isRemoved()) {
                  RivetPlotMembership.invalidate(sub);
               } else {
                  enforceSingleRivet(sub);
                  popIfSelfHosted(sub);
               }
            }
         }
      }
   }

   private static void popIfSelfHosted(ServerSubLevel sub) {
      if (RivetHostKey.isRivetSubLevel(sub)) {
         if (sub.getLevel() instanceof ServerLevel level) {
            if (sub.getPlot().getEmbeddedLevelAccessor().getBlockEntity(BlockPos.ZERO) instanceof RivetBlockEntity be) {
               if (!level.getBlockState(be.hostPos()).isAir() && be.hasInvalidHost(level, sub)) {
                  RivetBlockEntity.scheduleTeardownIfInvalidHost(level, sub.getUniqueId());
               }
            }
         }
      }
   }

   public static boolean enforceSingleRivet(ServerSubLevel sub) {
      Block rivet = (Block)SimulatedRivetsBlocks.RIVET.get();
      LevelPlot plot = sub.getPlot();
      ServerLevel level = sub.getLevel();
      boolean originIsRivet = plot.getEmbeddedLevelAccessor().getBlockState(BlockPos.ZERO).is(rivet);
      if (originIsRivet && level != null && !RivetPlotMembership.isDirty(level, sub.getUniqueId())) {
         RivetPlotMembership.noteAfterEnforce(sub, true);
         return false;
      }

      RivetPlotScan.BearingScanResult scan = RivetPlotScan.scanBearingCells(plot, rivet);
      RivetPlotMembership.noteAfterEnforce(sub, scan.bearingCount() > 0);
      if (scan.bearingCount() <= 1) {
         return false;
      }

      BlockPos kept = keptRivetWorldCell(plot, rivet, scan.representative());
      if (kept == null) {
         return false;
      }

      BlockPos plotOrigin = plot.getCenterBlock();
      EmbeddedPlotLevelAccessor embedded = plot.getEmbeddedLevelAccessor();
      boolean removed = false;

      for (BlockPos cell : scan.cells()) {
         if (!kept.equals(cell)) {
            BlockState state = sub.getLevel().getBlockState(cell);
            if (state.is(rivet)) {
               BlockPos local = cell.subtract(plotOrigin);
               if (embedded.destroyBlock(local, true, null, 3)) {
                  removed = true;
               }
            }
         }
      }

      return removed;
   }

   public static void cleanupRivetBlocksAfterMove(ServerLevel level, AssemblyTransform transform, Iterable<BlockPos> movedSources) {
      RivetBlock rivet = (RivetBlock)SimulatedRivetsBlocks.RIVET.get();

      for (BlockPos src : movedSources) {
         if (src != null) {
            BlockPos dst = transform.apply(src);
            BlockState state = level.getBlockState(dst);
            if (state.is(rivet)) {
               if (Sable.HELPER.getContaining(level, dst) instanceof ServerSubLevel ssl) {
                  RivetPlotMembership.markDirty(ssl);
               }

               if (!shouldRetainRivetBlockAt(level, dst, rivet)) {
                  level.destroyBlock(dst, true, null, 3);
               }
            }
         }
      }

      for (BlockPos src : movedSources) {
         if (src != null && Sable.HELPER.getContaining(level, src) instanceof ServerSubLevel ssl) {
            RivetPlotMembership.markDirty(ssl);
         }
      }
   }

   private static boolean shouldRetainRivetBlockAt(ServerLevel level, BlockPos levelPos, Block rivet) {
      if (Sable.HELPER.getContaining(level, levelPos) instanceof ServerSubLevel ssl && !ssl.isRemoved()) {
         RivetPlotScan.BearingScanResult scan = RivetPlotScan.scanBearingCells(ssl.getPlot(), rivet);
         BlockPos kept = keptRivetWorldCell(ssl.getPlot(), rivet, scan.representative());
         return kept != null && kept.equals(levelPos);
      } else {
         return false;
      }
   }

   @Nullable
   private static BlockPos keptRivetWorldCell(LevelPlot plot, Block rivet, @Nullable BlockPos scanRepresentative) {
      return plot.getEmbeddedLevelAccessor().getBlockState(BlockPos.ZERO).is(rivet) ? plot.getCenterBlock() : scanRepresentative;
   }
}
