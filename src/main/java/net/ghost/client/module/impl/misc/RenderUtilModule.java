package net.ghost.client.module.impl.misc;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.ghost.client.event.EventHandler;
import net.ghost.client.event.impl.Render3DEvent;
import net.ghost.client.module.ClientModule;
import net.ghost.client.module.ModuleCategory;
import net.ghost.client.module.setting.BooleanSetting;
import net.ghost.client.module.setting.ColorSetting;
import net.ghost.client.util.LevelUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12179;
import net.minecraft.class_12180;
import net.minecraft.class_1923;
import net.minecraft.class_238;
import net.minecraft.class_310;
import net.minecraft.class_634;

@Environment(EnvType.CLIENT)
public final class RenderUtilModule extends ClientModule {
   private static final double MARKER_Y = 63.0;
   private static final float LINE_WIDTH = 1.5F;
   private static final int CYAN = 65535;
   private static final int SOURCE_FILL_ALPHA = 40;
   private final BooleanSetting clearOnToggle = this.addSetting("clear-chunks-on-toggle", new BooleanSetting("Clear On Toggle", true));
   private final BooleanSetting highlightSources = this.addSetting("render-flagged-chunk", new BooleanSetting("Highlight Source Chunks", true));
   private final ColorSetting fillColor = this.addSetting("side-color", new ColorSetting("Fill Color", 687810600));
   private final ColorSetting lineColor = this.addSetting("line-color", new ColorSetting("Line Color", -55256));
   private final Set<class_1923> flaggedChunks = new HashSet<>();
   private final Set<class_1923> sourceChunks = new HashSet<>();
   private class_634 session;

   public RenderUtilModule() {
      super("render-util", "Render Util", "Renders the chunks flagged by Quantum.", ModuleCategory.BASE_RAID);
   }

   @Override
   protected void onEnable() {
      if (this.clearOnToggle.get()) {
         this.flaggedChunks.clear();
         this.sourceChunks.clear();
      }
   }

   private void ensureSession() {
      class_634 connection = class_310.method_1551().method_1562();
      if (connection != this.session) {
         this.session = connection;
         this.flaggedChunks.clear();
         this.sourceChunks.clear();
      }
   }

   public boolean hasFlaggedChunks() {
      this.ensureSession();
      return !this.flaggedChunks.isEmpty();
   }

   public boolean isFlagged(class_1923 pos) {
      this.ensureSession();
      return this.flaggedChunks.contains(pos);
   }

   public void addFlaggedChunks(Collection<class_1923> chunks) {
      this.ensureSession();
      this.flaggedChunks.addAll(chunks);
   }

   public void clearFlaggedChunks() {
      this.ensureSession();
      this.flaggedChunks.clear();
   }

   public void addSourceChunk(class_1923 pos) {
      this.ensureSession();
      this.sourceChunks.add(pos);
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      this.ensureSession();
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null && LevelUtil.isOverworld(mc.field_1687)) {
         class_12179 flagStyle = class_12179.method_75537(this.lineColor.argb(), 1.5F, this.fillColor.argb());
         boolean sources = this.highlightSources.get();

         for (class_1923 pos : this.flaggedChunks) {
            if (!sources || !this.sourceChunks.contains(pos)) {
               class_12180.method_75541(marker(pos), flagStyle).method_75533();
            }
         }

         if (sources) {
            class_12179 sourceStyle = class_12179.method_75537(-16711681, 1.5F, 671154175);

            for (class_1923 pos : this.sourceChunks) {
               class_12180.method_75541(marker(pos), sourceStyle).method_75533();
            }
         }
      }
   }

   private static class_238 marker(class_1923 pos) {
      double x = pos.field_9181 * 16.0;
      double z = pos.field_9180 * 16.0;
      return new class_238(x, 63.0, z, x + 16.0, 63.0, z + 16.0);
   }
}
