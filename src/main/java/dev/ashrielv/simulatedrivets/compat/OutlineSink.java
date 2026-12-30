/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat;

import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Placement-preview outline lines: Catnip's Outliner with Create, own renderer without. */
@OnlyIn(Dist.CLIENT)
public interface OutlineSink {
   void showLine(String keyPrefix, int index, Vec3 from, Vec3 to, int color, float lineWidth);

   void remove(String keyPrefix, int index);
}
