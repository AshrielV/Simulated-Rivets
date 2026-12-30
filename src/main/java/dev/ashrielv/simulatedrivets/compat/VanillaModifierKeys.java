/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Modifier keys without Create: the physical Alt/Ctrl keys. */
@OnlyIn(Dist.CLIENT)
public final class VanillaModifierKeys implements ModifierKeys {
   public boolean altDown() {
      return Screen.hasAltDown();
   }

   public boolean ctrlDown() {
      return Screen.hasControlDown();
   }

   public String altKeyName() {
      return "Alt";
   }

   public String ctrlKeyName() {
      return "Ctrl";
   }
}
