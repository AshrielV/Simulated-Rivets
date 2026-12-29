/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.rivet;

import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.neoforge.event.ForgeSablePrePhysicsTickEvent;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.plot.EmbeddedPlotLevelAccessor;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import dev.ashrielv.simulatedrivets.Config;
import dev.ashrielv.simulatedrivets.physics.UniversalDragCompensation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

public final class RivetCartDragCompensation {
   private RivetCartDragCompensation() {
   }

   public static void onPrePhysicsTick(ForgeSablePrePhysicsTickEvent event) {
      double fraction = Config.universalDragCompensationFraction();
      if (!(fraction <= 0.0)) {
         SubLevelPhysicsSystem physics = event.getPhysicsSystem();
         ServerLevel level = physics.getLevel();
         SubLevelContainer raw = SubLevelContainer.getContainer(level);
         if (raw instanceof ServerSubLevelContainer container) {
            double dt = event.getTimeStep();

            for (ServerSubLevel sub : container.getAllSubLevels()) {
               if (!sub.isRemoved() && RivetHostKey.isRivetSubLevel(sub)) {
                  RivetBlockEntity be = rivetBlockEntity(sub);
                  if (be != null && be.compensatesCartHostUniversalDrag()) {
                     UniversalDragCompensation.applyPartial(level, physics, sub, dt, fraction);
                  }
               }
            }
         }
      }
   }

   @Nullable
   private static RivetBlockEntity rivetBlockEntity(ServerSubLevel rivetSub) {
      EmbeddedPlotLevelAccessor embedded = rivetSub.getPlot().getEmbeddedLevelAccessor();
      return embedded.getBlockEntity(BlockPos.ZERO) instanceof RivetBlockEntity be ? be : null;
   }
}
