/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * With Create installed the tooltip goes through Create's tooltip system
 * (compat.create.CreateRivetTooltips); without it, this vanilla version.
 */
package dev.ashrielv.simulatedrivets.client.item;

import dev.ashrielv.simulatedrivets.SimulatedRivets;
import dev.ashrielv.simulatedrivets.compat.CreateCompat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@OnlyIn(Dist.CLIENT)
public final class RivetItemTooltips {
   private RivetItemTooltips() {
   }

   public static void register() {
      if (CreateCompat.isLoaded()) {
         CreateCompat.registerCreateTooltip();
      } else {
         NeoForge.EVENT_BUS.addListener(RivetItemTooltips::modifyVanilla);
      }
   }

   private static void modifyVanilla(ItemTooltipEvent event) {
      if (!event.getItemStack().is((Item) SimulatedRivets.RIVET.get())) {
         return;
      }
      String alt = CreateCompat.keys().altKeyName();
      String ctrl = CreateCompat.keys().ctrlKeyName();
      List<Component> lines = new ArrayList<>();
      lines.add(Component.literal(stripMarkup(I18n.get("item.simulatedrivets.rivet.tooltip.summary")))
         .withStyle(ChatFormatting.GRAY));
      lines.add(Component.empty());
      addBehaviour(lines, "item.simulatedrivets.rivet.tooltip.condition1", alt,
         "item.simulatedrivets.rivet.tooltip.behaviour1");
      addBehaviour(lines, "item.simulatedrivets.rivet.tooltip.condition2", alt,
         "item.simulatedrivets.rivet.tooltip.behaviour2");
      addBehaviour(lines, "item.simulatedrivets.rivet.tooltip.condition3", ctrl,
         "item.simulatedrivets.rivet.tooltip.behaviour3");
      event.getToolTip().addAll(1, lines);
   }

   private static void addBehaviour(List<Component> lines, String conditionKey, String keyName, String behaviourKey) {
      lines.add(Component.literal(stripMarkup(I18n.get(conditionKey, keyName)))
         .withStyle(ChatFormatting.GOLD));
      lines.add(Component.literal("  " + stripMarkup(I18n.get(behaviourKey)))
         .withStyle(ChatFormatting.GRAY));
   }

   /** The lang strings carry Create's _emphasis_ markup; vanilla tooltips show them plain. */
   private static String stripMarkup(String text) {
      return text.replace("_", "");
   }
}
