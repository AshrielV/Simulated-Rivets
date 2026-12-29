/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.rivet;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ashrielv.simulatedrivets.SimulatedRivetsBlocks;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public record RivetHostKey(@Nullable UUID hostSubLevelId, BlockPos cell) {
   public RivetHostKey {
      cell = cell.immutable();
   }

   public static RivetHostKey of(Level level, BlockPos cell) {
      SubLevel sub = Sable.HELPER.getContaining(level, cell);
      return sub != null && !sub.isRemoved() ? new RivetHostKey(sub.getUniqueId(), cell) : new RivetHostKey(null, cell);
   }

   public static boolean isRivetSubLevel(SubLevel sub) {
      return sub.getPlot().getEmbeddedLevelAccessor().getBlockState(BlockPos.ZERO).is((Block)SimulatedRivetsBlocks.RIVET.get());
   }

   public static RivetHostKey world(BlockPos cell) {
      return new RivetHostKey(null, cell.immutable());
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else {
         return !(obj instanceof RivetHostKey other) ? false : Objects.equals(this.hostSubLevelId, other.hostSubLevelId) && this.cell.equals(other.cell);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.hostSubLevelId, this.cell);
   }
}
