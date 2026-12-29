/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Trimmed from SimulatedCoastersClient: only the rivet client hooks.
 */
package dev.ashrielv.simulatedrivets;

import dev.ashrielv.simulatedrivets.client.item.RivetItemTooltips;
import dev.ashrielv.simulatedrivets.client.item.RivetPlacementHud;
import dev.ashrielv.simulatedrivets.client.item.RivetPlacementOutlineClient;
import dev.ashrielv.simulatedrivets.client.rivet.RivetPlacementAnimationClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;

@Mod(value = SimulatedRivets.MOD_ID, dist = Dist.CLIENT)
public class SimulatedRivetsClient {
   public SimulatedRivetsClient(IEventBus modEventBus, ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
      modEventBus.addListener(SimulatedRivetsClient::onClientSetup);
      NeoForge.EVENT_BUS.addListener(SimulatedRivetsClient::onRenderGuiLayerPost);
      NeoForge.EVENT_BUS.addListener(SimulatedRivetsClient::onClientTickPost);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RivetPlacementOutlineClient::onUseItemKey);
      NeoForge.EVENT_BUS.addListener(RivetPlacementOutlineClient::onRightClickBlock);
      NeoForge.EVENT_BUS.addListener(SimulatedRivetsClient::onClientLevelUnload);
   }

   private static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(RivetItemTooltips::register);
   }

   private static void onRenderGuiLayerPost(Post event) {
      if (event.getName().equals(VanillaGuiLayers.SELECTED_ITEM_NAME)) {
         Minecraft mc = Minecraft.getInstance();
         if (RivetPlacementHud.shouldShow(mc)) {
            RivetPlacementHud.render(mc, event.getGuiGraphics());
         }
      }
   }

   private static void onClientTickPost(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      RivetPlacementOutlineClient.clientTick(mc);
      RivetPlacementHud.clientTick(mc);
      if (mc.level instanceof ClientLevel cl) {
         RivetPlacementAnimationClient.clientTick(cl);
      } else {
         RivetPlacementAnimationClient.clientTick(null);
      }
   }

   private static void onClientLevelUnload(Unload event) {
      if (event.getLevel() instanceof ClientLevel) {
         RivetPlacementHud.clearOnLevelUnload();
         RivetPlacementAnimationClient.clearAll();
      }
   }
}
