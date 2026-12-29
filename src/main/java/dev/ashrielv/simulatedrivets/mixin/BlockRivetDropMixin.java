/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.mixin;

import dev.ashrielv.simulatedrivets.SimulatedRivetsBlocks;
import dev.ashrielv.simulatedrivets.rivet.RivetDrop;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public class BlockRivetDropMixin {
   @Inject(
      method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void simulatedrivets$spawnRivetLootOutward(
      BlockState state, Level level, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack tool, CallbackInfo ci
   ) {
      if (level instanceof ServerLevel serverLevel && state.is((Block)SimulatedRivetsBlocks.RIVET.get())) {
         Player player = entity instanceof Player p ? p : null;
         RivetDrop.spawn(serverLevel, pos, state, blockEntity, player, tool);
         ci.cancel();
      }
   }
}
