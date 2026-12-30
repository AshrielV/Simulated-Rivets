/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat.create;

import com.simibubi.create.AllKeys;
import dev.ashrielv.simulatedrivets.compat.ModifierKeys;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Modifier keys via Create's rebindable Alt/Ctrl keybinds. Only loaded when Create is present. */
@OnlyIn(Dist.CLIENT)
public final class CreateModifierKeys implements ModifierKeys {
   public boolean altDown() {
      return AllKeys.altDown();
   }

   public boolean ctrlDown() {
      return AllKeys.ctrlDown();
   }

   public String altKeyName() {
      return AllKeys.ALT_MODIFIER.getBoundKey();
   }

   public String ctrlKeyName() {
      return AllKeys.CTRL_MODIFIER.getBoundKey();
   }
}
