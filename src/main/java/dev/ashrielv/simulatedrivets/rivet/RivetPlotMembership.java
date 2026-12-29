/*
 * Simulated Rivets — the rivet feature extracted from Create: Coasters Simulated
 * by SilverGold (MIT License). See LICENSE and NOTICE.
 * Extracted from the decompiled 0.1.6 release; package/ids renamed, coaster,
 * cart and balloon features removed. Original copyright: SilverGold.
 */
package dev.ashrielv.simulatedrivets.rivet;

import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class RivetPlotMembership {
   private static final Map<ResourceKey<Level>, RivetPlotMembership.DimensionState> BY_DIM = new HashMap<>();

   private RivetPlotMembership() {
   }

   public static void noteRivet(ServerSubLevel sub) {
      ServerLevel level = sub.getLevel();
      if (level != null) {
         synchronized (BY_DIM) {
            RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
            state.rivetIds.add(sub.getUniqueId());
            state.knownNonRivet.remove(sub.getUniqueId());
            state.dirty.add(sub.getUniqueId());
         }
      }
   }

   public static void markDirty(ServerLevel level, UUID subId) {
      synchronized (BY_DIM) {
         RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
         state.dirty.add(subId);
         state.knownNonRivet.remove(subId);
      }
   }

   public static void markDirty(ServerSubLevel sub) {
      ServerLevel level = sub.getLevel();
      if (level != null) {
         markDirty(level, sub.getUniqueId());
      }
   }

   public static void invalidate(ServerSubLevel sub) {
      ServerLevel level = sub.getLevel();
      if (level != null) {
         UUID id = sub.getUniqueId();
         synchronized (BY_DIM) {
            RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
            state.rivetIds.remove(id);
            state.dirty.remove(id);
            state.knownNonRivet.remove(id);
         }
      }
   }

   public static void clearDimension(ResourceKey<Level> dimension) {
      synchronized (BY_DIM) {
         BY_DIM.remove(dimension);
      }
   }

   public static boolean beginEnforcePass(ServerLevel level) {
      long gameTime = level.getGameTime();
      synchronized (BY_DIM) {
         RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
         if (state.enforcedGameTime == gameTime) {
            return false;
         }

         BY_DIM.put(level.dimension(), new RivetPlotMembership.DimensionState(gameTime, state.rivetIds, state.dirty, state.knownNonRivet));
      }

      reconcileLive(level);
      return true;
   }

   public static List<ServerSubLevel> rivetsAndDirty(ServerLevel level) {
      SubLevelContainer raw = SubLevelContainer.getContainer(level);
      if (raw instanceof ServerSubLevelContainer container) {
         Set<UUID> ids;
         synchronized (BY_DIM) {
            RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
            ids = new HashSet<>(state.rivetIds);
            ids.addAll(state.dirty);
         }

         List<ServerSubLevel> out = new ArrayList<>(ids.size());

         for (UUID id : ids) {
            if (container.getSubLevel(id) instanceof ServerSubLevel server && !server.isRemoved()) {
               out.add(server);
            }
         }

         return out;
      } else {
         return List.of();
      }
   }

   public static boolean isDirty(ServerLevel level, UUID subId) {
      synchronized (BY_DIM) {
         RivetPlotMembership.DimensionState state = BY_DIM.get(level.dimension());
         return state != null && state.dirty.contains(subId);
      }
   }

   public static void clearDirty(ServerLevel level, UUID subId) {
      synchronized (BY_DIM) {
         RivetPlotMembership.DimensionState state = BY_DIM.get(level.dimension());
         if (state != null) {
            state.dirty.remove(subId);
         }
      }
   }

   public static void noteAfterEnforce(ServerSubLevel sub, boolean hasRivetBlocks) {
      ServerLevel level = sub.getLevel();
      if (level != null) {
         UUID id = sub.getUniqueId();
         synchronized (BY_DIM) {
            RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
            state.dirty.remove(id);
            if (hasRivetBlocks) {
               state.rivetIds.add(id);
               state.knownNonRivet.remove(id);
            } else {
               state.rivetIds.remove(id);
               state.knownNonRivet.add(id);
            }
         }
      }
   }

   private static void reconcileLive(ServerLevel level) {
      SubLevelContainer raw = SubLevelContainer.getContainer(level);
      if (raw instanceof ServerSubLevelContainer container) {
         HashSet live = new HashSet();

         for (ServerSubLevel sub : container.getAllSubLevels()) {
            if (!sub.isRemoved()) {
               UUID id = sub.getUniqueId();
               live.add(id);
               boolean knownRivet;
               boolean knownNon;
               boolean dirty;
               synchronized (BY_DIM) {
                  RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
                  knownRivet = state.rivetIds.contains(id);
                  knownNon = state.knownNonRivet.contains(id);
                  dirty = state.dirty.contains(id);
               }

               if (!knownRivet && !knownNon && !dirty) {
                  if (RivetHostKey.isRivetSubLevel(sub)) {
                     synchronized (BY_DIM) {
                        RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
                        state.rivetIds.add(id);
                     }
                  } else {
                     synchronized (BY_DIM) {
                        RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
                        state.knownNonRivet.add(id);
                     }
                  }
               }
            }
         }

         synchronized (BY_DIM) {
            RivetPlotMembership.DimensionState state = BY_DIM.computeIfAbsent(level.dimension(), d -> RivetPlotMembership.DimensionState.empty());
            pruneMissing(state.rivetIds, live);
            pruneMissing(state.dirty, live);
            pruneMissing(state.knownNonRivet, live);
         }
      } else {
         clearDimension(level.dimension());
      }
   }

   private static void pruneMissing(Set<UUID> set, Set<UUID> live) {
      Iterator<UUID> it = set.iterator();

      while (it.hasNext()) {
         if (!live.contains(it.next())) {
            it.remove();
         }
      }
   }

   private record DimensionState(long enforcedGameTime, Set<UUID> rivetIds, Set<UUID> dirty, Set<UUID> knownNonRivet) {
      static RivetPlotMembership.DimensionState empty() {
         return new RivetPlotMembership.DimensionState(Long.MIN_VALUE, new HashSet<>(), new HashSet<>(), new HashSet<>());
      }
   }
}
