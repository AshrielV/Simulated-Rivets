/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.rivet;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper.AssemblyTransform;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.EmbeddedPlotLevelAccessor;
import dev.ashrielv.simulatedrivets.SimulatedRivetsBlocks;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public final class RivetAssembly {
   private RivetAssembly() {
   }

   public static void onHostBlocksMoved(ServerLevel level, AssemblyTransform transform, Iterable<BlockPos> movedSources, @Nullable UUID sourceSubLevelId) {
      RivetHostIndex index = RivetHostIndex.get(level);
      ServerLevel resultingLevel = transform.getLevel();

      for (BlockPos oldCell : movedSources) {
         if (oldCell != null) {
            BlockPos newCell = transform.apply(oldCell);
            RivetHostKey newHostKey = RivetHostKey.of(resultingLevel, newCell);
            rebindAnchorsOnHostCell(index, level, oldCell, newHostKey, transform);
         }
      }

      refreshAllRivetHostLocks(level);
   }

   private static void rebindAnchorsOnHostCell(RivetHostIndex index, ServerLevel level, BlockPos oldCell, RivetHostKey newHostKey, AssemblyTransform transform) {
      for (RivetAnchorKey anchor : new ArrayList<>(index.anchorsOnHostCell(oldCell))) {
         rebindAnchor(index, level, anchor, newHostKey, transform);
      }
   }

   private static void rebindAnchor(RivetHostIndex index, ServerLevel level, RivetAnchorKey anchor, RivetHostKey newHostKey, AssemblyTransform transform) {
      UUID rivetId = index.removeAnchor(anchor);
      if (rivetId != null) {
         Direction newFace = transform.getRotation().rotate(anchor.face());
         RivetPlacement.Attachment attachment = RivetPlacement.rotateAttachment(
            anchor.face(), new RivetPlacement.Attachment(anchor.lx(), anchor.ly(), anchor.lz()), transform
         );
         RivetAnchorKey newAnchor = anchor.withHost(newHostKey).withFaceAndAttachment(newFace, attachment);
         index.register(newAnchor, rivetId);
         ServerSubLevel rivetSub = findRivetSubLevel(level, rivetId);
         if (rivetSub != null) {
            RivetBlockEntity be = rivetBlockEntity(rivetSub);
            if (be != null) {
               be.rebindHost(newHostKey, newFace, attachment);
               be.applyHostLock(rivetSub);
            }
         }
      }
   }

   @Nullable
   private static ServerSubLevel findRivetSubLevel(ServerLevel level, UUID rivetId) {
      SubLevelContainer raw = SubLevelContainer.getContainer(level);
      if (raw instanceof ServerSubLevelContainer container) {
         return container.getSubLevel(rivetId) instanceof ServerSubLevel ssl && !ssl.isRemoved() ? ssl : null;
      } else {
         return null;
      }
   }

   @Nullable
   private static RivetBlockEntity rivetBlockEntity(ServerSubLevel rivetSub) {
      EmbeddedPlotLevelAccessor embedded = rivetSub.getPlot().getEmbeddedLevelAccessor();
      return embedded.getBlockEntity(BlockPos.ZERO) instanceof RivetBlockEntity be ? be : null;
   }

   public static void refreshAllRivetHostLocks(ServerLevel level) {
      SubLevelContainer raw = SubLevelContainer.getContainer(level);
      if (raw instanceof ServerSubLevelContainer container) {
         for (SubLevel sub : container.getAllSubLevels()) {
            if (sub instanceof ServerSubLevel rivetSub
               && !rivetSub.isRemoved()
               && rivetSub.getPlot().getEmbeddedLevelAccessor().getBlockState(BlockPos.ZERO).is((Block)SimulatedRivetsBlocks.RIVET.get())) {
               RivetBlockEntity be = rivetBlockEntity(rivetSub);
               if (be != null) {
                  be.applyHostLock(rivetSub);
               }
            }
         }
      }
   }
}
