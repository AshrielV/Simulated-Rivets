/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.client.item;

import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.item.ItemDescription.Builder;
import dev.ashrielv.simulatedrivets.SimulatedRivets;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@OnlyIn(Dist.CLIENT)
public final class RivetItemTooltips {
   private RivetItemTooltips() {
   }

   public static void register() {
      TooltipModifier.REGISTRY.register((Item)SimulatedRivets.RIVET.get(), RivetItemTooltips::modify);
   }

   private static void modify(ItemTooltipEvent event) {
      String alt = AllKeys.ALT_MODIFIER.getBoundKey();
      String ctrl = AllKeys.CTRL_MODIFIER.getBoundKey();
      Builder builder = new Builder(Palette.STANDARD_CREATE);
      builder.addSummary(I18n.get("item.simulatedrivets.rivet.tooltip.summary", new Object[0]));
      builder.addBehaviour(
         I18n.get("item.simulatedrivets.rivet.tooltip.condition1", new Object[]{alt}),
         I18n.get("item.simulatedrivets.rivet.tooltip.behaviour1", new Object[0])
      );
      builder.addBehaviour(
         I18n.get("item.simulatedrivets.rivet.tooltip.condition2", new Object[]{alt}),
         I18n.get("item.simulatedrivets.rivet.tooltip.behaviour2", new Object[0])
      );
      builder.addBehaviour(
         I18n.get("item.simulatedrivets.rivet.tooltip.condition3", new Object[]{ctrl}),
         I18n.get("item.simulatedrivets.rivet.tooltip.behaviour3", new Object[0])
      );
      event.getToolTip().addAll(1, builder.build().getCurrentLines());
   }
}
