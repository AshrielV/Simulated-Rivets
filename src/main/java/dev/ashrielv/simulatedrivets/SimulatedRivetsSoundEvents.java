/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Trimmed from SimulatedCoastersSoundEvents: only the rivet sounds.
 */
package dev.ashrielv.simulatedrivets;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SimulatedRivetsSoundEvents {
   public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, SimulatedRivets.MOD_ID);
   public static final DeferredHolder<SoundEvent, SoundEvent> RIVET_ROTATE = SOUND_EVENTS.register(
      "rivet.rotate", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SimulatedRivets.MOD_ID, "rivet.rotate"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> RIVET_PLACE = SOUND_EVENTS.register(
      "rivet.place", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SimulatedRivets.MOD_ID, "rivet.place"))
   );

   private SimulatedRivetsSoundEvents() {
   }

   public static void register(IEventBus modEventBus) {
      SOUND_EVENTS.register(modEventBus);
   }
}
