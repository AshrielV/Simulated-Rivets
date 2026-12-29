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
import dev.ashrielv.simulatedrivets.rivet.RivetPlacementCollision;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockItem.class)
public abstract class BlockItemRivetCollisionMixin {
   @Shadow
   protected abstract boolean mustSurvive();

   @WrapMethod(method = "canPlace(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z")
   private boolean simulatedrivets$rivetShapeAwareCanPlace(BlockPlaceContext context, BlockState state, Operation<Boolean> original) {
      if (!RivetPlacement.shouldBypassSablePlacementCollision(context)) {
         return (Boolean)original.call(new Object[]{context, state});
      } else {
         return this.mustSurvive() && !state.canSurvive(context.getLevel(), context.getClickedPos())
            ? false
            : !RivetPlacementCollision.hasShapeObstruction(context, state);
      }
   }
}
