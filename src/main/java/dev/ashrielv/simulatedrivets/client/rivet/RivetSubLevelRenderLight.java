/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.client.rivet;

import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ashrielv.simulatedrivets.SimulatedRivetsBlocks;
import dev.ashrielv.simulatedrivets.rivet.RivetBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class RivetSubLevelRenderLight {
   private static final ThreadLocal<BlockPos> PROBE = new ThreadLocal<>();

   private RivetSubLevelRenderLight() {
   }

   public static void begin(ClientSubLevel sub, BlockState state) {
      if (state.is((Block)SimulatedRivetsBlocks.RIVET.get())) {
         if (sub.getLevel() instanceof ClientLevel level) {
            RivetBlockEntity be = sub.getPlot().getEmbeddedLevelAccessor().getBlockEntity(BlockPos.ZERO) instanceof RivetBlockEntity rivetBe ? rivetBe : null;
            PROBE.set(RivetSubLevelLightSample.probeCell(level, sub, state, be));
         }
      }
   }

   public static void end() {
      PROBE.remove();
   }

   @Nullable
   public static BlockPos probePos() {
      return PROBE.get();
   }
}
