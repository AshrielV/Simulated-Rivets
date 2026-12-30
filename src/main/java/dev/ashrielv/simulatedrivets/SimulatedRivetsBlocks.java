/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Trimmed from SimulatedCoastersBlocks: only the rivet block / block entity.
 */
package dev.ashrielv.simulatedrivets;

import dev.ashrielv.simulatedrivets.compat.CreateCompat;
import dev.ashrielv.simulatedrivets.rivet.RivetBlock;
import dev.ashrielv.simulatedrivets.rivet.RivetBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;

public final class SimulatedRivetsBlocks {
   public static final Blocks BLOCKS = DeferredRegister.createBlocks(SimulatedRivets.MOD_ID);
   public static final DeferredBlock<RivetBlock> RIVET = BLOCKS.register("rivet", () -> CreateCompat.createRivetBlock(RivetBlock.defaultProperties()));
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SimulatedRivets.MOD_ID);
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RivetBlockEntity>> RIVET_BE = BLOCK_ENTITY_TYPES.register(
      "rivet", () -> Builder.of(RivetBlockEntity::new, new Block[]{(Block)RIVET.get()}).build(null)
   );

   private SimulatedRivetsBlocks() {
   }
}
