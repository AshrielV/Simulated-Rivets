/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.vanilla.VanillaSingleSubLevelRenderData;
import dev.ashrielv.simulatedrivets.SimulatedRivetsBlocks;
import dev.ashrielv.simulatedrivets.client.rivet.RivetPlacementAnimationClient;
import dev.ashrielv.simulatedrivets.client.rivet.RivetSubLevelRenderLight;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VanillaSingleSubLevelRenderData.class)
public abstract class VanillaSingleSubLevelRenderDataRivetMixin {
   @Shadow
   private ClientSubLevel subLevel;
   @Shadow
   private BlockState singleBlockState;

   @Inject(
      method = "renderSingleBlock(Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;DDD)V",
      at = @At(
         value = "INVOKE",
         target = "Ldev/ryanhcode/sable/platform/SableSubLevelRenderPlatform;tesselateBlock(Ldev/ryanhcode/sable/sublevel/render/vanilla/SingleBlockSubLevelWrapper;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/util/RandomSource;JILnet/minecraft/client/renderer/RenderType;)V",
         shift = Shift.BEFORE
      )
   )
   private void simulatedrivets$beforeTesselate(
      RenderType layer,
      VertexConsumer consumer,
      Matrix4f modelView,
      double camX,
      double camY,
      double camZ,
      CallbackInfo ci,
      @Local(name = "stack") PoseStack stack
   ) {
      RivetSubLevelRenderLight.begin(this.subLevel, this.singleBlockState);
      if (RivetPlacementAnimationClient.hasActive()) {
         if (this.singleBlockState.is((Block)SimulatedRivetsBlocks.RIVET.get())) {
            float progress = RivetPlacementAnimationClient.progress(this.subLevel.getUniqueId());
            if (!(progress < 0.0F)) {
               float remaining = 1.0F - RivetPlacementAnimationClient.easeIn(progress);
               float yOffset = 0.5F * remaining;
               float angleRad = (float)Math.toRadians(90.0 * remaining);
               Matrix4f anim = new Matrix4f().translate(0.5F, 0.9375F, 0.5F).rotateY(angleRad).translate(-0.5F, -0.9375F, -0.5F).translate(0.0F, yOffset, 0.0F);
               stack.last().pose().mul(anim);
               stack.last().normal().mul(new Matrix3f(anim));
            }
         }
      }
   }

   @Inject(
      method = "renderSingleBlock(Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;DDD)V",
      at = @At(
         value = "INVOKE",
         target = "Ldev/ryanhcode/sable/platform/SableSubLevelRenderPlatform;tesselateBlock(Ldev/ryanhcode/sable/sublevel/render/vanilla/SingleBlockSubLevelWrapper;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/util/RandomSource;JILnet/minecraft/client/renderer/RenderType;)V",
         shift = Shift.AFTER
      )
   )
   private void simulatedrivets$afterTesselate(
      RenderType layer, VertexConsumer consumer, Matrix4f modelView, double camX, double camY, double camZ, CallbackInfo ci
   ) {
      RivetSubLevelRenderLight.end();
   }
}
