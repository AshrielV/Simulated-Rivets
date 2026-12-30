/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat.create;

import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.ashrielv.simulatedrivets.SimulatedRivets;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Rivet item tooltip via Create's tooltip system, as in the original mod. Only loaded when Create is present. */
@OnlyIn(Dist.CLIENT)
public final class CreateRivetTooltips {
   private CreateRivetTooltips() {
   }

   public static void register() {
      TooltipModifier.REGISTRY.register((Item) SimulatedRivets.RIVET.get(), CreateRivetTooltips::modify);
   }

   private static void modify(ItemTooltipEvent event) {
      String alt = AllKeys.ALT_MODIFIER.getBoundKey();
      String ctrl = AllKeys.CTRL_MODIFIER.getBoundKey();
      ItemDescription.Builder builder = new ItemDescription.Builder(FontHelper.Palette.STANDARD_CREATE);
      builder.addSummary(I18n.get("item.simulatedrivets.rivet.tooltip.summary"));
      builder.addBehaviour(
         I18n.get("item.simulatedrivets.rivet.tooltip.condition1", alt),
         I18n.get("item.simulatedrivets.rivet.tooltip.behaviour1")
      );
      builder.addBehaviour(
         I18n.get("item.simulatedrivets.rivet.tooltip.condition2", alt),
         I18n.get("item.simulatedrivets.rivet.tooltip.behaviour2")
      );
      builder.addBehaviour(
         I18n.get("item.simulatedrivets.rivet.tooltip.condition3", ctrl),
         I18n.get("item.simulatedrivets.rivet.tooltip.behaviour3")
      );
      event.getToolTip().addAll(1, builder.build().getCurrentLines());
   }
}
