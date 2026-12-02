package net.ghost.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ClientBrand {
   public static final String NAME = "Ghost";
   public static final String WINDOW_TITLE = "Ghost Client";
   public static final String LOGGER_NAME = "Ghost";

   private ClientBrand() {
   }
}
