package net.ghost.client.module.impl.render.character.designs;

import net.ghost.client.module.impl.render.character.kit.Bone;
import net.ghost.client.module.impl.render.character.kit.Canvas;
import net.ghost.client.module.impl.render.character.kit.Decal;
import net.ghost.client.module.impl.render.character.kit.Paint2D;
import net.ghost.client.module.impl.render.character.kit.Shape2D;
import net.ghost.client.module.impl.render.character.kit.CharacterDesign;
import net.ghost.client.module.impl.render.character.kit.Motion;
import net.ghost.client.module.impl.render.character.kit.Paint;
import net.ghost.client.module.impl.render.character.kit.Part;
import net.ghost.client.module.impl.render.character.kit.Rig;
import net.ghost.client.module.impl.render.character.kit.Shape;
import net.ghost.client.module.impl.render.character.kit.Shapes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Ghost Client's own character: a bedsheet ghost with big black oval eyes.
 * One class, three looks: classic white, Shadow (dark sheet, glowing eyes) and King (gold crown).
 * Units are Minecraft model pixels: feet at y=0, top of the head around y=33, the face points to +Z.
 */
@Environment(EnvType.CLIENT)
public final class GhostDesign extends CharacterDesign {
   public static final int CLASSIC = 0;
   public static final int SHADOW = 1;
   public static final int KING = 2;
   public static final int PUMPKIN = 3;

   private static final float HEAD_Y = 27.0F;
   private static final float HEM_Y = 4.2F;

   private final int style;
   private final int light;
   private final int dark;
   private final int eye;
   private final int line;

   public GhostDesign() {
      this("ghost", "Ghost", CLASSIC);
   }

   public GhostDesign(String id, String name, int style) {
      super(id, name);
      this.style = style;
      if (style == SHADOW) {
         this.light = 0xFF3B3354;
         this.dark = 0xFF1A1626;
         this.eye = 0xFFB46CFF;
         this.line = 0xFF0B0912;
      } else {
         this.light = 0xFFF7F7FA;
         this.dark = 0xFFC9CAD3;
         this.eye = 0xFF101014;
         this.line = 0xFF3A3A44;
      }
   }

   public static GhostDesign shadow() {
      return new GhostDesign("ghost_shadow", "Shadow Ghost", SHADOW);
   }

   public static GhostDesign pumpkin() {
      return new GhostDesign("ghost_pumpkin", "Pumpkin Ghost", PUMPKIN);
   }

   public static GhostDesign king() {
      return new GhostDesign("ghost_king", "Ghost King", KING);
   }

   @Override
   protected void define(Rig rig) {
      rig.scale(1.0F).outline(this.line, 0.12F).occlusion(0.4F).firstPersonArms(false);
      Paint sheet = this.sheet();

      rig.part(Bone.BODY).pivot(0.0F, 24.0F, 0.0F).shape(this.body().paint(sheet)).detail(1.4F).resolution(1.15F);

      Part head = rig.part(Bone.HEAD)
         .pivot(0.0F, 23.0F, 0.0F)
         .shape(this.style == PUMPKIN ? pumpkinHead() : this.head(sheet))
         .detail(1.5F)
         .resolution(1.2F)
         .neck(0.0F, 22.0F, 0.0F, 0.0F, 1.0F, 0.0F, 3.5F)
         .look(0.6F, 0.0F, 45.0F)
         .decal(this.style == PUMPKIN ? pumpkinFace() : this.eyes());
      if (this.style == KING) {
         rig.extra("crown", head).shape(crown()).detail(0.9F).resolution(0.9F).flatLight(0.25F);
      }

      Part arm = rig.part(Bone.RIGHT_ARM).pivot(-5.0F, 21.0F, 0.0F).grip(-7.8F, 11.2F, 0.9F).shape(drape(sheet)).swing(0.45F, 28.0F);
      rig.part(Bone.LEFT_ARM).mirrorOf(arm);

      Part tail = rig.part(Bone.RIGHT_LEG).pivot(-2.2F, 9.0F, 0.0F).shape(tail(sheet)).swing(0.3F, 16.0F);
      rig.part(Bone.LEFT_LEG).mirrorOf(tail);

      rig.extra("hem", Bone.BODY)
         .shape(this.hem().paint(sheet))
         .motion(Motion.cloth())
         .detail(1.0F);
   }

   private Paint sheet() {
      Paint p = Paint.vertical(this.dark, 1.0F, this.light, 22.0F).noise(this.dark, 7.0F, 0.05F);
      return this.style == SHADOW ? p.glow(0.12F) : p;
   }

   /** Radius of the sheet at height y and angle a, with soft vertical folds lower down. */
   private static float sheetRadius(float y, float a) {
      float t = clamp((23.0F - y) / 18.0F, 0.0F, 1.0F);
      float flare = 5.1F + 1.6F * t * t + 0.4F * t;
      float folds = t * (0.32F * (float)Math.sin(a * 7.0F + y * 0.22F) + 0.16F * (float)Math.sin(a * 13.0F - y * 0.4F));
      return flare + folds;
   }

   /** Upper sheet from the neck down to the waist. */
   private Shape body() {
      return Shapes.field((x, y, z) -> {
         float rho = (float)Math.sqrt(x * x + z * z);
         float side = rho - sheetRadius(y, (float)Math.atan2(x, z));
         return 0.8F * Math.max(side, Math.max(y - 24.0F, 9.5F - y));
      }, -8.0F, 8.5F, -8.0F, 8.0F, 25.0F, 8.0F);
   }

   /** Lower sheet that ends in a scalloped hem; it sways like cloth. */
   private Shape hem() {
      return Shapes.field((x, y, z) -> {
         float rho = (float)Math.sqrt(x * x + z * z);
         float a = (float)Math.atan2(x, z);
         float scallop = 1.0F - Math.abs((float)Math.cos(a * 3.5F));
         float wave = 2.6F + 1.7F * scallop * scallop + 0.25F * (float)Math.sin(a * 11.0F + 1.3F);
         float side = rho - sheetRadius(y, a);
         return 0.75F * Math.max(side, Math.max(y - 11.0F, wave - y));
      }, -9.0F, 1.5F, -9.0F, 9.0F, 11.5F, 9.0F);
   }

   /** Big round head that melts into the sheet. The eyes are painted on as a decal (see eyes()). */
   private Shape head(Paint sheet) {
      return Shapes.blend(
         2.2F,
         Shapes.ellipsoid(0.0F, HEAD_Y, 0.0F, 5.7F, 5.9F, 5.1F),
         Shapes.cone(0.0F, 21.0F, 0.0F, 5.1F, 0.0F, 25.0F, 0.0F, 5.45F)
      ).paint(sheet);
   }

   /** Two big glossy oval eyes, slightly tilted, with a soft shine. */
   private Decal eyes() {
      Canvas c = new Canvas(320, 220);
      int rim = this.style == SHADOW ? 0x66B46CFF : 0x30000000;
      for (int side = -1; side <= 1; side += 2) {
         float ex = 160.0F + side * 80.0F;
         float ey = 112.0F;
         Shape2D oval = Shape2D.ellipse(ex, ey, 46.0F, 78.0F).rotate(side * 8.0F, ex, ey);
         c.fill(oval.inflate(7.0F), rim, 6.0F);
         c.fill(oval, Paint2D.radial(ex - side * 6.0F, ey - 22.0F, 70.0F, this.eye, this.eye, this.style == SHADOW ? 0xFF5A1E9C : 0xFF000000));
         c.fill(Shape2D.ellipse(ex - 14.0F, ey - 38.0F, 11.0F, 17.0F).rotate(-20.0F, ex - 14.0F, ey - 38.0F), 0xE6FFFFFF, 2.0F);
         c.fill(Shape2D.circle(ex + 14.0F, ey + 34.0F, 5.5F), 0x80FFFFFF, 1.5F);
      }
      Decal d = Decal.front(c, 0.0F, 27.2F, 5.0F, 8.8F, 6.05F).depth(3.0F, 1.5F).maxAngle(75.0F).flatLight(1.0F).occlusion(0.0F);
      return d;
   }

   /** Ribbed jack-o'-lantern head with a curly stem. */
   private static Shape pumpkinHead() {
      Paint skin = Paint.radial(0xFFFF9A1F, 0.0F, 30.0F, 3.0F, 7.0F, 0xFFD9620B).noise(0xFFE9790F, 3.0F, 0.08F);
      Shape pumpkin = Shapes.field((x, y, z) -> {
         float dy = (y - HEAD_Y) / 4.9F;
         float rho = (float)Math.sqrt(x * x + z * z);
         float a = (float)Math.atan2(x, z);
         float rib = 1.0F - 0.06F * (float)Math.abs(Math.cos(a * 4.0F));
         float r = 5.9F * rib;
         float qx = rho / r;
         return 0.8F * ((float)Math.sqrt(qx * qx + dy * dy) - 1.0F) * Math.min(r, 4.9F);
      }, -6.5F, 21.0F, -6.5F, 6.5F, 33.0F, 6.5F).paint(skin);
      Shape neck = Shapes.cylinder(0.0F, 21.0F, 0.0F, 0.0F, 23.5F, 0.0F, 4.6F, 0.6F).paint(Paint.of(0xFFF2F2F5));
      Shape stem = Shapes.blend(
         0.4F,
         Shapes.capsule(0.0F, 31.0F, 0.0F, 0.3F, 33.8F, -0.3F, 0.75F),
         Shapes.capsule(0.3F, 33.8F, -0.3F, 1.3F, 34.4F, -0.2F, 0.5F)
      ).paint(Paint.vertical(0xFF3E6B22, 31.0F, 0xFF6E9B3A, 34.5F));
      return Shapes.union(Shapes.blend(0.8F, pumpkin, neck), stem);
   }

   /** Carved face: triangle eyes, a little nose and a jagged grin, glowing like a candle inside. */
   private static Decal pumpkinFace() {
      Canvas c = new Canvas(320, 240);
      int glow = 0xFFFFD84A;
      int deep = 0xFFFF8A00;
      for (int side = -1; side <= 1; side += 2) {
         float ex = 160.0F + side * 70.0F;
         c.fill(Shape2D.polygon(ex - 34.0F, 92.0F, ex + 34.0F, 92.0F, ex + side * 10.0F, 34.0F), Paint2D.radial(ex, 80.0F, 50.0F, glow, deep), 2.0F);
      }
      c.fill(Shape2D.polygon(146.0F, 124.0F, 174.0F, 124.0F, 160.0F, 104.0F), deep, 2.0F);
      c.fill(Shape2D.polygon(
         52.0F, 150.0F, 84.0F, 166.0F, 104.0F, 150.0F, 128.0F, 170.0F, 160.0F, 152.0F, 192.0F, 170.0F, 216.0F, 150.0F, 236.0F, 166.0F, 268.0F, 150.0F,
         250.0F, 196.0F, 214.0F, 214.0F, 196.0F, 196.0F, 160.0F, 216.0F, 124.0F, 196.0F, 106.0F, 214.0F, 70.0F, 196.0F
      ), Paint2D.radial(160.0F, 180.0F, 120.0F, glow, deep), 2.0F);
      return Decal.front(c, 0.0F, 26.6F, 5.5F, 9.0F, 6.75F).depth(3.0F, 1.5F).maxAngle(75.0F).flatLight(1.0F).occlusion(0.0F).glow();
   }

   /** The sheet held out by an arm underneath: a wide flap from the shoulder that hangs in folds. */
   private static Shape drape(Paint sheet) {
      Shape flap = Shapes.blend(
         2.0F,
         Shapes.ellipsoid(-5.0F, 19.8F, 0.0F, 1.6F, 2.4F, 3.6F),
         Shapes.ellipsoid(-6.9F, 15.6F, 0.1F, 1.7F, 3.4F, 3.9F),
         Shapes.ellipsoid(-7.3F, 11.8F, 0.2F, 1.3F, 2.6F, 3.5F)
      );
      Shape drips = Shapes.union(
         Shapes.capsule(-7.0F, 10.6F, 2.0F, -7.2F, 9.0F, 2.2F, 0.75F),
         Shapes.capsule(-7.5F, 10.6F, 0.0F, -7.8F, 8.6F, 0.0F, 0.75F),
         Shapes.capsule(-7.2F, 10.8F, -2.0F, -7.4F, 9.4F, -2.2F, 0.65F)
      );
      return Shapes.blend(1.0F, flap, drips).paint(sheet);
   }

   /** Two rounded lumps under the hem, like the ghost's feet, that sway when walking. */
   private static Shape tail(Paint sheet) {
      return Shapes.blend(
         0.9F,
         Shapes.ellipsoid(-2.3F, 5.5F, 0.6F, 1.8F, 2.6F, 1.9F),
         Shapes.ellipsoid(-2.4F, 2.1F, 1.3F, 1.9F, 1.5F, 2.1F)
      ).paint(sheet);
   }

   private static Shape crown() {
      int gold = 0xFFF2C230;
      int deep = 0xFFB8860B;
      Paint metal = Paint.vertical(deep, 31.0F, gold, 34.0F).noise(0xFFFFE27A, 1.5F, 0.15F);
      Shape band = Shapes.subtract(
         Shapes.cylinder(0.0F, 31.8F, 0.0F, 0.0F, 33.4F, 0.0F, 3.4F, 0.2F),
         Shapes.cylinder(0.0F, 30.8F, 0.0F, 0.0F, 34.8F, 0.0F, 2.75F, 0.0F)
      );
      Shape[] spikes = new Shape[5];
      for (int i = 0; i < spikes.length; i++) {
         float a = (float)Math.toRadians(i * 72.0F);
         float sx = (float)Math.sin(a) * 3.1F;
         float sz = (float)Math.cos(a) * 3.1F;
         spikes[i] = Shapes.cone(sx, 33.1F, sz, 0.8F, sx * 1.05F, 35.4F, sz * 1.05F, 0.12F);
      }
      Shape gem = Shapes.sphere(0.0F, 32.6F, 3.45F, 0.55F).color(0xFFE0245E);
      return Shapes.union(Shapes.union(band, Shapes.union(spikes)).paint(metal), gem).move(0.0F, -0.4F, 0.0F);
   }

   private static float clamp(float v, float lo, float hi) {
      return Math.max(lo, Math.min(hi, v));
   }
}
