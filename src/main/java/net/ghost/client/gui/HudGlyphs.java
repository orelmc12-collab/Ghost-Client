package net.ghost.client.gui;

import imgui.ImDrawList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class HudGlyphs {
   private static final float TAU = (float) (Math.PI * 2);

   private HudGlyphs() {
   }

   static int ink(int argb, float alpha) {
      return EgyptDraw.col(argb, alpha);
   }

   static int vitality(float fraction) {
      float f = Math.max(0.0F, Math.min(1.0F, fraction));
      return f >= 0.55F ? EgyptDraw.mix(-4944641, -12600956, (f - 0.55F) / 0.45F) : EgyptDraw.mix(-2537681, -4944641, f / 0.55F);
   }

   static float approach(float current, float target, float rate, float dt) {
      float next = current + (target - current) * (1.0F - (float)Math.exp(-rate * dt));
      return Math.abs(next - target) < 5.0E-4F ? target : next;
   }

   static float easeOutQuint(float t) {
      float inv = 1.0F - Math.max(0.0F, Math.min(1.0F, t));
      return 1.0F - inv * inv * inv * inv * inv;
   }

   static void register(ImDrawList dl, float x0, float x1, float y, float thickness, int abgr) {
      if (!(x1 - x0 < 2.0F)) {
         float mid = (x0 + x1) * 0.5F;
         int clear = abgr & 16777215;
         dl.addRectFilledMultiColor(x0, y, mid, y + thickness, clear, abgr, abgr, clear);
         dl.addRectFilledMultiColor(mid, y, x1, y + thickness, abgr, clear, clear, abgr);
      }
   }

   static void arc(ImDrawList dl, float cx, float cy, float r, float from, float sweep, float thickness, int abgr) {
      if (!(Math.abs(sweep) < 0.002F) && (abgr >>> 24 & 0xFF) != 0) {
         int segments = Math.max(6, Math.round(Math.abs(sweep) / (float) (Math.PI * 2) * 40.0F));
         dl.pathClear();
         dl.pathArcTo(cx, cy, r, from, from + sweep, segments);
         dl.pathStroke(abgr, 0, thickness);
      }
   }

   /** Ghost Client glyph: a little ghost outline (round head, wavy hem, two eyes). Kept the old name so callers don't change. */
   static void ankh(ImDrawList dl, float cx, float cy, float h, float thickness, int abgr) {
      ghost(dl, cx, cy, h, thickness, abgr);
   }

   static void ghost(ImDrawList dl, float cx, float cy, float h, float thickness, int abgr) {
      float w = h * 0.36F;
      float top = cy - h * 0.5F;
      float headY = top + w;
      float bottom = cy + h * 0.5F;
      dl.pathClear();
      dl.pathArcTo(cx, headY, w, (float)Math.PI, TAU, 14);
      dl.pathLineTo(cx + w, bottom);
      dl.pathLineTo(cx + w * 0.5F, bottom - h * 0.14F);
      dl.pathLineTo(cx, bottom);
      dl.pathLineTo(cx - w * 0.5F, bottom - h * 0.14F);
      dl.pathLineTo(cx - w, bottom);
      dl.pathStroke(abgr, 1, thickness);
      float er = Math.max(thickness * 0.75F, h * 0.065F);
      dl.addCircleFilled(cx - w * 0.38F, headY + h * 0.02F, er, abgr, 8);
      dl.addCircleFilled(cx + w * 0.38F, headY + h * 0.02F, er, abgr, 8);
   }

   static void sparkle(ImDrawList dl, float cx, float cy, float r, int abgr) {
      float w = r * 0.3F;
      dl.addQuadFilled(cx, cy - r, cx + w, cy, cx, cy + r, cx - w, cy, abgr);
      dl.addQuadFilled(cx - r, cy, cx, cy - w, cx + r, cy, cx, cy + w, abgr);
   }

   static void hourglass(ImDrawList dl, float cx, float cy, float h, float thickness, int abgr) {
      float half = h * 0.5F;
      float w = h * 0.36F;
      dl.addLine(cx - w, cy - half, cx + w, cy - half, abgr, thickness);
      dl.addLine(cx - w, cy + half, cx + w, cy + half, abgr, thickness);
      dl.addTriangleFilled(cx - w * 0.8F, cy - half, cx + w * 0.8F, cy - half, cx, cy, abgr);
      dl.addTriangle(cx - w * 0.8F, cy + half, cx + w * 0.8F, cy + half, cx, cy, abgr, thickness);
   }

   /** Ghost face (two tall glowing eyes inside a round head). Kept the old name so callers don't change. */
   static void horusEye(ImDrawList dl, float cx, float cy, float r, float thickness, int abgr) {
      dl.addCircle(cx, cy, r * 1.05F, abgr, 24, thickness);
      float ew = r * 0.2F;
      float eh = r * 0.36F;
      for (int side = -1; side <= 1; side += 2) {
         float ex = cx + side * r * 0.38F;
         dl.addBezierCubic(ex, cy - eh, ex + ew * 1.3F, cy - eh, ex + ew * 1.3F, cy + eh, ex, cy + eh, abgr, thickness, 10);
         dl.addBezierCubic(ex, cy - eh, ex - ew * 1.3F, cy - eh, ex - ew * 1.3F, cy + eh, ex, cy + eh, abgr, thickness, 10);
         dl.addCircleFilled(ex, cy, ew * 0.75F, abgr, 10);
      }
   }
}
