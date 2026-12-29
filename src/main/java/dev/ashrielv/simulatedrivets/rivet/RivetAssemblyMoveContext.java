/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.rivet;

public final class RivetAssemblyMoveContext {
   private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

   private RivetAssemblyMoveContext() {
   }

   public static boolean isActive() {
      return ACTIVE.get();
   }

   public static void begin() {
      ACTIVE.set(true);
   }

   public static void end() {
      ACTIVE.remove();
   }
}
