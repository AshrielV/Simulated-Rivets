/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat.create;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import dev.ashrielv.simulatedrivets.rivet.RivetBlock;

/**
 * Rivet block variant used when Create is installed: implements IWrenchable
 * (inheriting RivetBlock.onWrenched, which returns PASS so the Create wrench
 * leaves rivets alone, as in the original mod).
 */
public class CreateRivetBlock extends RivetBlock implements IWrenchable {
   public CreateRivetBlock(Properties properties) {
      super(properties);
   }
}
