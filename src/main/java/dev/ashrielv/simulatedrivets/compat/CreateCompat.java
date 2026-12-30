/*
 * Simulated Rivets — Create is an optional dependency. Classes in
 * compat.create reference Create/Catnip directly and are only loaded
 * (via reflection from CreateCompat) when Create is installed.
 */
package dev.ashrielv.simulatedrivets.compat;

import dev.ashrielv.simulatedrivets.rivet.RivetBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;

/**
 * Create is optional. Everything that touches Create/Catnip classes lives in
 * compat.create and is instantiated reflectively here, only when Create is
 * installed; otherwise vanilla fallbacks are used.
 */
public final class CreateCompat {
   private static Boolean loaded;

   private CreateCompat() {
   }

   public static boolean isLoaded() {
      if (loaded == null) {
         loaded = ModList.get() != null && ModList.get().isLoaded("create");
      }
      return loaded;
   }

   /** Rivet block: IWrenchable variant with Create, plain block without. */
   public static RivetBlock createRivetBlock(BlockBehaviour.Properties properties) {
      if (isLoaded()) {
         try {
            return (RivetBlock) Class.forName("dev.ashrielv.simulatedrivets.compat.create.CreateRivetBlock")
               .getConstructor(BlockBehaviour.Properties.class)
               .newInstance(properties);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Create is installed but the Create rivet block variant failed to load", e);
         }
      }
      return new RivetBlock(properties);
   }

   @OnlyIn(Dist.CLIENT)
   public static ModifierKeys keys() {
      return ClientHolder.KEYS;
   }

   @OnlyIn(Dist.CLIENT)
   public static OutlineSink outlines() {
      return ClientHolder.OUTLINES;
   }

   /** Registers the Create-style item tooltip. Call only when isLoaded(). */
   @OnlyIn(Dist.CLIENT)
   public static void registerCreateTooltip() {
      try {
         Class.forName("dev.ashrielv.simulatedrivets.compat.create.CreateRivetTooltips")
            .getMethod("register")
            .invoke(null);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("Create is installed but the Create tooltip failed to register", e);
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static final class ClientHolder {
      private static final ModifierKeys KEYS = instantiate(
         "dev.ashrielv.simulatedrivets.compat.create.CreateModifierKeys", VanillaModifierKeys::new);
      private static final OutlineSink OUTLINES = instantiate(
         "dev.ashrielv.simulatedrivets.compat.create.CreateOutlineSink", VanillaOutlineSink::new);

      private static <T> T instantiate(String createClassName, java.util.function.Supplier<T> vanillaFallback) {
         if (isLoaded()) {
            try {
               @SuppressWarnings("unchecked")
               T instance = (T) Class.forName(createClassName).getDeclaredConstructor().newInstance();
               return instance;
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException("Create is installed but " + createClassName + " failed to load", e);
            }
         }
         return vanillaFallback.get();
      }
   }
}
