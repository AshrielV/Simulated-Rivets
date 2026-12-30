/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/**
 * Outline renderer used when Create (and Catnip's Outliner) is absent.
 * Each line is drawn as a thin oriented box, refreshed every client tick
 * by the placement preview and expired shortly after it stops refreshing.
 */
@OnlyIn(Dist.CLIENT)
public final class VanillaOutlineSink implements OutlineSink {
   private record Line(Vec3 from, Vec3 to, int color, float width, long expiresAtMs) {
   }

   private static final long LINE_TTL_MS = 200L;
   private final Map<String, Line> lines = new ConcurrentHashMap<>();

   public VanillaOutlineSink() {
      NeoForge.EVENT_BUS.addListener(this::onRenderLevelStage);
   }

   public void showLine(String keyPrefix, int index, Vec3 from, Vec3 to, int color, float lineWidth) {
      lines.put(keyPrefix + "#" + index, new Line(from, to, color, lineWidth, System.currentTimeMillis() + LINE_TTL_MS));
   }

   public void remove(String keyPrefix, int index) {
      lines.remove(keyPrefix + "#" + index);
   }

   private void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || lines.isEmpty()) {
         return;
      }
      long now = System.currentTimeMillis();
      lines.values().removeIf(line -> line.expiresAtMs() < now);
      if (lines.isEmpty()) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      Vec3 camera = event.getCamera().getPosition();
      PoseStack poseStack = event.getPoseStack();
      poseStack.pushPose();
      poseStack.translate(-camera.x, -camera.y, -camera.z);
      Matrix4f pose = poseStack.last().pose();
      MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
      VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugFilledBox());
      for (Line line : lines.values()) {
         drawLineBox(consumer, pose, line);
      }
      bufferSource.endBatch(RenderType.debugFilledBox());
      poseStack.popPose();
   }

   private static void drawLineBox(VertexConsumer consumer, Matrix4f pose, Line line) {
      Vec3 dir = line.to().subtract(line.from());
      double length = dir.length();
      if (length < 1.0E-9) {
         return;
      }
      dir = dir.scale(1.0 / length);
      Vec3 reference = Math.abs(dir.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
      Vec3 u = dir.cross(reference).normalize();
      Vec3 v = dir.cross(u).normalize();
      double half = line.width() / 2.0;
      Vec3[] corners = new Vec3[8];
      for (int i = 0; i < 8; i++) {
         Vec3 end = (i & 4) == 0 ? line.from() : line.to();
         double su = (i & 1) == 0 ? -half : half;
         double sv = (i & 2) == 0 ? -half : half;
         corners[i] = end.add(u.scale(su)).add(v.scale(sv));
      }
      int r = FastColor.ARGB32.red(line.color());
      int g = FastColor.ARGB32.green(line.color());
      int b = FastColor.ARGB32.blue(line.color());
      int[][] faces = {
         {0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1},
         {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}
      };
      for (int[] face : faces) {
         for (int idx : face) {
            Vec3 c = corners[idx];
            consumer.addVertex(pose, (float) c.x, (float) c.y, (float) c.z).setColor(r, g, b, 255);
         }
      }
   }
}
