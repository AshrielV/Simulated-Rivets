/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 */
package dev.ashrielv.simulatedrivets;

import com.mojang.logging.LogUtils;
import dev.ashrielv.simulatedrivets.rivet.RivetCartDragCompensation;
import dev.ashrielv.simulatedrivets.rivet.RivetDisassemblyEnforcer;
import dev.ashrielv.simulatedrivets.rivet.RivetPlaceAnimPayload;
import dev.ashrielv.simulatedrivets.rivet.RivetPlacePayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import org.slf4j.Logger;

@Mod(SimulatedRivets.MOD_ID)
public class SimulatedRivets {
   public static final String MOD_ID = "simulatedrivets";
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final Items ITEMS = DeferredRegister.createItems(MOD_ID);
   public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
   public static final DeferredItem<Item> RIVET = ITEMS.registerItem("rivet", Item::new, new Properties().stacksTo(64));
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_CREATIVE_TAB = CREATIVE_MODE_TABS.register(
      "main",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.simulatedrivets"))
         .icon(() -> new ItemStack((ItemLike)RIVET.get()))
         .displayItems((params, output) -> output.accept((ItemLike)RIVET.get()))
         .build()
   );

   public SimulatedRivets(IEventBus modEventBus, ModContainer modContainer) {
      SimulatedRivetsBlocks.BLOCKS.register(modEventBus);
      SimulatedRivetsBlocks.BLOCK_ENTITY_TYPES.register(modEventBus);
      SimulatedRivetsSoundEvents.register(modEventBus);
      ITEMS.register(modEventBus);
      CREATIVE_MODE_TABS.register(modEventBus);
      NeoForge.EVENT_BUS.addListener(RivetDisassemblyEnforcer::onPrePhysicsTick);
      NeoForge.EVENT_BUS.addListener(RivetCartDragCompensation::onPrePhysicsTick);
      modEventBus.addListener(SimulatedRivets::registerPayloads);
      modContainer.registerConfig(Type.COMMON, Config.SPEC);
   }

   // Same payloads (and registrar version string) as Create: Coasters Simulated,
   // under this mod's namespace.
   private static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar reg = event.registrar(MOD_ID);
      reg.playToServer(RivetPlacePayload.TYPE, RivetPlacePayload.STREAM_CODEC, RivetPlacePayload::handleOnServer);
      reg.playToClient(RivetPlaceAnimPayload.TYPE, RivetPlaceAnimPayload.STREAM_CODEC, RivetPlaceAnimPayload::handleOnClient);
   }
}
