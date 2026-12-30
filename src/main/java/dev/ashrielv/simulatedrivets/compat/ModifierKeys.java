/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Alt/Ctrl modifier state and display names, from Create's keybinds when present. */
@OnlyIn(Dist.CLIENT)
public interface ModifierKeys {
   boolean altDown();

   boolean ctrlDown();

   String altKeyName();

   String ctrlKeyName();
}
