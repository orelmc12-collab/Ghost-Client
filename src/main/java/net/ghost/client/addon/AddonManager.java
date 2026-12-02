package net.ghost.client.addon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.ghost.client.config.ModuleConfigStore;
import net.ghost.client.module.ClientModule;
import net.ghost.client.module.ModuleRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class AddonManager {
   private static final Logger LOGGER = LoggerFactory.getLogger("Ghost");
   public static final String ENTRYPOINT = "ghost";
   private static final String CLIENT_PACKAGE = "net.ghost.client";
   private static List<GhostAddon> addons;
   private static boolean configLoaded;

   private AddonManager() {
   }

   public static List<GhostAddon> addons() {
      List<GhostAddon> loaded = addons;
      return loaded != null ? loaded : List.of();
   }

   public static void init() {
      if (addons == null) {
         List<GhostAddon> loaded = create();
         loaded.removeIf(addonx -> !run(addonx, "register its categories", GhostAddon::onRegisterCategories));
         loaded.removeIf(addonx -> {
            if (run(addonx, "initialise", GhostAddon::onInitialize)) {
               return false;
            }

            removeModules(addonx);
            return true;
         });

         for (GhostAddon addon : loaded) {
            LOGGER.info(
               "[Ghost] Loaded addon {} v{} by {}",
               new Object[]{addon.name(), addon.version(), addon.authors().isEmpty() ? "unknown" : String.join(", ", addon.authors())}
            );
         }

         addons = List.copyOf(loaded);
      }
   }

   public static void configLoaded() {
      if (addons != null && !configLoaded) {
         configLoaded = true;
         List<GhostAddon> loaded = new ArrayList<>(addons);
         loaded.removeIf(addon -> {
            if (run(addon, "start", GhostAddon::onConfigLoaded)) {
               return false;
            }

            removeModules(addon);
            return true;
         });
         addons = List.copyOf(loaded);
      }
   }

   private static List<GhostAddon> create() {
      List<GhostAddon> created = new ArrayList<>();

      List<EntrypointContainer<GhostAddon>> containers;
      try {
         containers = FabricLoader.getInstance().getEntrypointContainers("ghost", GhostAddon.class);
      } catch (RuntimeException | LinkageError e) {
         LOGGER.error("[Ghost] Could not list addons; starting without them", e);
         return created;
      }

      for (EntrypointContainer<GhostAddon> container : containers) {
         ModMetadata metadata = container.getProvider().getMetadata();

         GhostAddon addon;
         String pkg;
         try {
            addon = (GhostAddon)container.getEntrypoint();
            pkg = addon.getPackage();
         } catch (RuntimeException | LinkageError e) {
            LOGGER.error("[Ghost] Addon {} ({}) could not be created and is skipped", new Object[]{metadata.getName(), metadata.getId(), e});
            continue;
         }

         addon.bind(metadata);
         String problem = packageProblem(addon, pkg, created);
         if (problem != null) {
            LOGGER.error("[Ghost] Addon {} is skipped: {}", addon.name(), problem);
         } else {
            addon.packageName = pkg;
            created.add(addon);
         }
      }

      return created;
   }

   private static String packageProblem(GhostAddon addon, String pkg, List<GhostAddon> created) {
      if (pkg != null && addon.getClass().getName().startsWith(pkg + ".")) {
         if (overlap(pkg, "net.ghost.client")) {
            return "its package " + pkg + " overlaps Ghost Client's own (net.ghost.client)";
         }

         for (GhostAddon other : created) {
            if (overlap(pkg, other.packageName)) {
               return "its package "
                  + pkg
                  + " overlaps "
                  + other.name()
                  + "'s ("
                  + other.packageName
                  + "); an addon made from the template needs its package renamed";
            }
         }

         return null;
      } else {
         return "getPackage() is \"" + pkg + "\", which doesn't hold its class " + addon.getClass().getName();
      }
   }

   private static boolean overlap(String a, String b) {
      return (a + ".").startsWith(b + ".") || (b + ".").startsWith(a + ".");
   }

   private static boolean run(GhostAddon addon, String step, Consumer<GhostAddon> action) {
      try {
         action.accept(addon);
         return true;
      } catch (RuntimeException | LinkageError e) {
         LOGGER.error("[Ghost] Addon {} failed to {} and is skipped{}", new Object[]{addon.name(), step, reportHint(addon), e});
         return false;
      }
   }

   private static String reportHint(GhostAddon addon) {
      try {
         GhostAddon.GithubRepo repo = addon.getRepo();
         String where = repo != null ? repo.url() + "/issues" : addon.getWebsite();
         return where != null ? " - report it at " + where : "";
      } catch (RuntimeException | LinkageError e) {
         return "";
      }
   }

   private static void removeModules(GhostAddon addon) {
      String prefix = addon.packageName + ".";

      for (ClientModule module : ModuleRegistry.all()) {
         if (module.getClass().getName().startsWith(prefix)) {
            ModuleConfigStore.getInstance().release(module);
            if (module.isEnabled()) {
               module.setEnabled(false);
            }

            ModuleRegistry.remove(module);
         }
      }
   }
}
