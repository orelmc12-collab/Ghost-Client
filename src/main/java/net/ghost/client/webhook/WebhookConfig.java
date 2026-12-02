package net.ghost.client.webhook;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record WebhookConfig(String url, String username, String avatarUrl) {
   public static final String DEFAULT_USERNAME = "Ghost";
   public static final String DEFAULT_AVATAR_URL = "";

   public WebhookConfig {
      url = normalizeRequired(url, "url");
      username = normalizeOptional(username, "Ghost");
      avatarUrl = normalizeOptional(avatarUrl, "");
   }

   public WebhookConfig(String url) {
      this(url, "Ghost", "");
   }

   private static String normalizeRequired(String value, String fieldName) {
      String normalized = normalizeOptional(value, null);
      if (normalized == null) {
         throw new IllegalArgumentException(fieldName + " cannot be blank");
      } else {
         return normalized;
      }
   }

   private static String normalizeOptional(String value, String fallback) {
      if (value == null) {
         return fallback;
      }

      String normalized = value.trim();
      return normalized.isEmpty() ? fallback : normalized;
   }
}
