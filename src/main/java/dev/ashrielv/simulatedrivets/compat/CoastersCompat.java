/*
 * Simulated Rivets — new code written for the extraction (MIT License).
 *
 * The original rivet code asked Create: Coasters Simulated's balloon/cart
 * classes whether a host was a balloon or a coaster cart. Those features are
 * not part of this mod, so the same questions are answered here by registry
 * id instead: if Create: Coasters Simulated is also installed, rivets still
 * refuse balloon hosts and still get universal-drag compensation on cart
 * sub-levels; without it, both checks simply never match.
 */
package dev.ashrielv.simulatedrivets.compat;

import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ashrielv.simulatedrivets.rivet.RivetPlotScan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class CoastersCompat {
   private static final ResourceLocation RED_BALLOON_ID = ResourceLocation.fromNamespaceAndPath("simulatedcoasters", "red_balloon");
   private static final ResourceLocation COASTER_CART_ID = ResourceLocation.fromNamespaceAndPath("simulatedcoasters", "coaster_cart");

   private CoastersCompat() {
   }

   public static boolean isBalloonBlockState(BlockState state) {
      return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(RED_BALLOON_ID);
   }

   public static boolean isBalloonSubLevel(SubLevel sub) {
      return isBalloonBlockState(sub.getPlot().getEmbeddedLevelAccessor().getBlockState(BlockPos.ZERO));
   }

   /**
    * A cart sub-level is one whose plot contains a coaster cart block — the
    * same classification Create: Coasters Simulated uses.
    */
   public static boolean isCartSubLevel(@Nullable SubLevel sub) {
      if (sub == null || sub.isRemoved()) {
         return false;
      }

      Block cartBlock = BuiltInRegistries.BLOCK.getOptional(COASTER_CART_ID).orElse(null);
      return cartBlock != null && RivetPlotScan.representativeBearingPlotPos(sub.getPlot(), cartBlock) != null;
   }
}
