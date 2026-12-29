/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ashrielv.simulatedrivets.rivet.RivetPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockPlaceContext.class)
public abstract class BlockPlaceContextRivetCollisionMixin {
   @WrapMethod(method = "canPlace")
   private boolean simulatedrivets$bypassSableUnitCollisionOnRivet(Operation<Boolean> original) {
      BlockPlaceContext self = (BlockPlaceContext)(Object)this;
      if (!RivetPlacement.shouldBypassSablePlacementCollision(self)) {
         return (Boolean)original.call(new Object[0]);
      }

      BlockPos clicked = self.getClickedPos();
      return self.replacingClickedOnBlock() || self.getLevel().getBlockState(clicked).canBeReplaced(self);
   }
}
