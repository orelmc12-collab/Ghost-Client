package net.ghost.client.module.impl.render.character.designs;

import net.ghost.client.module.impl.render.character.kit.Bone;
import net.ghost.client.module.impl.render.character.kit.Canvas;
import net.ghost.client.module.impl.render.character.kit.CharacterDesign;
import net.ghost.client.module.impl.render.character.kit.Decal;
import net.ghost.client.module.impl.render.character.kit.Motion;
import net.ghost.client.module.impl.render.character.kit.Paint;
import net.ghost.client.module.impl.render.character.kit.Paint2D;
import net.ghost.client.module.impl.render.character.kit.Part;
import net.ghost.client.module.impl.render.character.kit.Rig;
import net.ghost.client.module.impl.render.character.kit.Shape;
import net.ghost.client.module.impl.render.character.kit.Shape2D;
import net.ghost.client.module.impl.render.character.kit.Shapes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Ghost Bot: Ghost Client's little robot mascot. Rounded metal body, a screen for a face that shows
 * glowing ghost eyes, an antenna with a soul light and a glowing chest core.
 */
@Environment(EnvType.CLIENT)
public final class GhostBot extends CharacterDesign {
   private static final int METAL = 0xFFE4E7EE;
   private static final int METAL_DARK = 0xFF9AA0AE;
   private static final int JOINT = 0xFF3A3F4C;
   private static final int SCREEN = 0xFF0D0F16;
   private static final int SOUL = 0xFFB98CFF;

   public GhostBot() {
      super("ghost_bot", "Ghost Bot");
   }

   @Override
   protected void define(Rig rig) {
      rig.scale(1.0F).outline(0xFF1A1C24, 0.12F).occlusion(0.45F);
      Paint metal = Paint.vertical(METAL_DARK, 2.0F, METAL, 30.0F).noise(0xFFD2D6E0, 4.0F, 0.05F);

      Part head = rig.part(Bone.HEAD)
         .pivot(0.0F, 24.0F, 0.0F)
         .shape(head(metal))
         .detail(1.2F)
         .neck(0.0F, 24.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.5F)
         .look(0.7F, 0.0F, 50.0F)
         .decal(face());
      rig.extra("antenna", head)
         .shape(antenna())
         .detail(0.8F)
         .motion(Motion.none().hang(0.6F).spring(0.5F, 0.4F).limit(25.0F));

      rig.part(Bone.BODY).pivot(0.0F, 24.0F, 0.0F).shape(body(metal)).detail(1.2F).decal(core());

      Part arm = rig.part(Bone.RIGHT_ARM)
         .pivot(-5.4F, 22.3F, 0.0F)
         .grip(-6.0F, 11.8F, 0.6F)
         .shape(arm(metal))
         .joint(-5.8F, 17.4F, 0.0F, 0.6F);
      rig.part(Bone.LEFT_ARM).mirrorOf(arm);

      Part leg = rig.part(Bone.RIGHT_LEG)
         .pivot(-2.1F, 12.0F, 0.0F)
         .shape(leg(metal))
         .joint(-2.1F, 6.6F, 0.0F, 0.6F);
      rig.part(Bone.LEFT_LEG).mirrorOf(leg);
   }

   private static Shape head(Paint metal) {
      Shape shell = Shapes.box(0.0F, 28.6F, 0.0F, 4.3F, 3.9F, 3.8F, 1.3F).paint(metal);
      Shape screen = Shapes.box(0.0F, 28.5F, 3.55F, 3.3F, 2.7F, 0.6F, 0.8F).color(SCREEN);
      Shape ears = Shapes.union(
         Shapes.cylinder(-4.0F, 28.6F, 0.0F, -4.9F, 28.6F, 0.0F, 1.3F, 0.3F),
         Shapes.cylinder(4.0F, 28.6F, 0.0F, 4.9F, 28.6F, 0.0F, 1.3F, 0.3F)
      ).color(JOINT);
      Shape neck = Shapes.cylinder(0.0F, 23.6F, 0.0F, 0.0F, 25.2F, 0.0F, 1.5F, 0.2F).color(JOINT);
      return Shapes.union(Shapes.subtract(0.2F, shell, Shapes.box(0.0F, 28.5F, 4.2F, 3.4F, 2.8F, 0.7F, 0.8F)), screen, ears, neck);
   }

   /** The screen face: two glowing ghost eyes and a small smile, with scanlines. */
   private static Decal face() {
      Canvas c = new Canvas(256, 208);
      for (int side = -1; side <= 1; side += 2) {
         float ex = 128.0F + side * 54.0F;
         c.fill(Shape2D.ellipse(ex, 92.0F, 26.0F, 42.0F), Paint2D.radial(ex, 78.0F, 52.0F, 0xFFF3E9FF, SOUL, 0xFF7A3FE0), 3.0F);
      }
      c.fill(Shape2D.arc(128.0F, 128.0F, 26.0F, 20.0F, 160.0F, 9.0F), SOUL, 2.0F);
      for (int y = 8; y < 208; y += 12) {
         c.fill(Shape2D.box(128.0F, y, 128.0F, 1.5F, 0.0F), 0x22B98CFF);
      }
      return Decal.front(c, 0.0F, 28.5F, 4.4F, 6.4F, 5.2F).depth(1.2F, 0.8F).maxAngle(60.0F).flatLight(1.0F).occlusion(0.0F).glow();
   }

   private static Shape antenna() {
      Shape rod = Shapes.capsule(0.0F, 32.2F, 0.0F, 0.0F, 35.0F, 0.0F, 0.28F).color(JOINT);
      Shape light = Shapes.sphere(0.0F, 35.4F, 0.0F, 0.75F).paint(Paint.of(SOUL).glow(1.0F));
      return Shapes.union(rod, light);
   }

   private static Shape body(Paint metal) {
      Shape chest = Shapes.box(0.0F, 18.6F, 0.0F, 4.0F, 5.0F, 2.5F, 1.2F).paint(metal);
      Shape belt = Shapes.box(0.0F, 13.2F, 0.0F, 3.7F, 0.9F, 2.3F, 0.5F).color(JOINT);
      return Shapes.union(chest, belt);
   }

   /** Glowing chest core shaped like a small ghost. */
   private static Decal core() {
      Canvas c = new Canvas(128, 128);
      Shape2D ghost = Shape2D.union(
         Shape2D.circle(64.0F, 52.0F, 30.0F),
         Shape2D.box(64.0F, 78.0F, 30.0F, 26.0F, 0.0F)
      ).subtract(Shape2D.union(Shape2D.circle(44.0F, 106.0F, 10.0F), Shape2D.circle(84.0F, 106.0F, 10.0F)));
      c.fill(ghost.inflate(6.0F), 0x664B2C8C, 6.0F);
      c.fill(ghost, Paint2D.radial(64.0F, 50.0F, 60.0F, 0xFFF3E9FF, SOUL), 2.0F);
      c.fill(Shape2D.ellipse(52.0F, 54.0F, 6.0F, 10.0F), SCREEN, 1.0F);
      c.fill(Shape2D.ellipse(76.0F, 54.0F, 6.0F, 10.0F), SCREEN, 1.0F);
      return Decal.front(c, 0.0F, 19.4F, 2.5F, 5.2F, 5.2F).depth(1.0F, 0.8F).maxAngle(60.0F).flatLight(1.0F).occlusion(0.0F).glow();
   }

   private static Shape arm(Paint metal) {
      Shape shoulder = Shapes.sphere(-5.4F, 22.3F, 0.0F, 1.6F).color(JOINT);
      Shape upper = Shapes.capsule(-5.5F, 21.6F, 0.0F, -5.8F, 17.6F, 0.0F, 1.15F).paint(metal);
      Shape elbow = Shapes.sphere(-5.8F, 17.4F, 0.0F, 1.0F).color(JOINT);
      Shape fore = Shapes.capsule(-5.8F, 17.0F, 0.0F, -6.0F, 13.4F, 0.3F, 1.2F).paint(metal);
      Shape hand = Shapes.blend(
         0.4F,
         Shapes.box(-6.0F, 12.0F, 0.5F, 1.0F, 1.1F, 1.1F, 0.5F),
         Shapes.capsule(-6.0F, 11.0F, 1.2F, -6.0F, 11.4F, 1.6F, 0.4F)
      ).color(JOINT);
      return Shapes.union(shoulder, upper, elbow, fore, hand);
   }

   private static Shape leg(Paint metal) {
      Shape hip = Shapes.sphere(-2.1F, 12.0F, 0.0F, 1.3F).color(JOINT);
      Shape thigh = Shapes.capsule(-2.1F, 11.6F, 0.0F, -2.1F, 7.0F, 0.0F, 1.3F).paint(metal);
      Shape knee = Shapes.sphere(-2.1F, 6.6F, 0.0F, 1.1F).color(JOINT);
      Shape shin = Shapes.capsule(-2.1F, 6.2F, 0.0F, -2.1F, 2.0F, 0.0F, 1.35F).paint(metal);
      Shape foot = Shapes.intersect(Shapes.box(-2.1F, 0.9F, 0.6F, 1.6F, 0.95F, 2.4F, 0.6F), Shapes.above(0.0F)).color(JOINT);
      return Shapes.union(hip, thigh, knee, shin, foot);
   }
}
