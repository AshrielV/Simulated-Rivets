/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Trimmed from the original Config: only the rivet-relevant setting is kept,
 * with the same key and default.
 */
package dev.ashrielv.simulatedrivets;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;

public final class Config {
   private static final Builder BUILDER = new Builder();
   public static final DoubleValue UNIVERSAL_DRAG_COMPENSATION_FRACTION = BUILDER.comment(
         new String[]{
            "Fraction of dimension universal drag to compensate for rivets hosted on cart sub-levels (0-1).",
            "Only applies when Create: Coasters Simulated carts are present. Higher resists damping more;",
            "values near 1 can overshoot when contacts share the same sub-step."
         }
      )
      .defineInRange("universalDragCompensationFraction", 1.0, 0.0, 1.0);
   static final ModConfigSpec SPEC = BUILDER.build();

   private Config() {
   }

   public static double universalDragCompensationFraction() {
      return (Double)UNIVERSAL_DRAG_COMPENSATION_FRACTION.get();
   }
}
