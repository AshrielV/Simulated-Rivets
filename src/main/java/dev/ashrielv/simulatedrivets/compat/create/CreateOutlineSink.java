/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat.create;

import dev.ashrielv.simulatedrivets.compat.OutlineSink;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Placement outline via Catnip's Outliner, as in the original mod. Only loaded when Create is present. */
@OnlyIn(Dist.CLIENT)
public final class CreateOutlineSink implements OutlineSink {
   public void showLine(String keyPrefix, int index, Vec3 from, Vec3 to, int color, float lineWidth) {
      Outliner.getInstance().showLine(Pair.of(keyPrefix, index), from, to).colored(color).lineWidth(lineWidth);
   }

   public void remove(String keyPrefix, int index) {
      Outliner.getInstance().remove(Pair.of(keyPrefix, index));
   }
}
