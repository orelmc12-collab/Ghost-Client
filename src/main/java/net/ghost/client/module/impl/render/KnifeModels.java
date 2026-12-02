package net.ghost.client.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class KnifeModels {
   static final int KARAMBIT_DETAIL = 2;
   static final float KARAMBIT_RING_X = -16.0F;
   static final float KARAMBIT_RING_Y = -1.0F;
   static final float KARAMBIT_BLADE_LENGTH = 21.0F;
   static final float[] KARAMBIT_TIP = karambitTip();
   private static final float KATANA_BOW = 0.0016F;
   static final float KATANA_BOW_FROM = 3.0F;
   static final float KATANA_BOW_RADIUS = 312.5F;

   private KnifeModels() {
   }

   private static float grain(int x, int y, int z) {
      int h = x * 73856093 ^ y * 19349663 ^ z * 83492791;
      h ^= h >>> 13;
      h *= 1540483477;
      h ^= h >>> 15;
      return 0.92F + 0.08F * ((h & 1023) / 1023.0F);
   }

   /** Ghost Flip blade: straight spine, scalloped "ghost hem" edge, glowing soul channel and two little eye holes. */
   static KnifeMesh butterflyBlade() {
      KnifeMesh.Voxels v = new KnifeMesh.Voxels();

      for (int x = -3; x <= 21; x++) {
         int top = x <= 12 ? 2 : Math.round(2.0F - (x - 12) * 3.0F / 9.0F);
         int bottom = x <= 14 ? -2 : Math.round(-2.0F + (float)Math.pow((x - 14) / 7.0F, 2.0) * 1.0F);
         if (x >= 2 && x <= 14 && Math.floorMod(x, 4) == 1) {
            bottom = -1;
         }

         for (int y = bottom; y <= top; y++) {
            int ink;
            if (x < 0) {
               ink = 5;
            } else if (x <= 1) {
               ink = 8;
            } else if (y == bottom) {
               ink = 2;
            } else if (y == top) {
               ink = 1;
            } else if (y == 0 && x >= 7 && x <= 13) {
               ink = 6;
            } else {
               ink = 0;
            }

            v.set(x, y, 0, ink, grain(x, y, 0));
         }
      }

      v.clear(3, 1, 0);
      v.clear(5, 1, 0);
      return v.mesh(0.0F, 22.0F);
   }

   /** A tiny ghost (5 wide, 5 tall: round head, two eyes, wavy hem) used as an inlay on the Ghost Flip handles. */
   private static boolean ghostInlay(int dx, int y) {
      if (dx < 0 || dx > 4 || y < -2 || y > 2) {
         return false;
      } else if (y == 2) {
         return dx >= 1 && dx <= 3;
      } else if (y == 0 || y == -2) {
         return dx % 2 == 0;
      } else {
         return true;
      }
   }

   /** Ghost Flip handle: dark grip with two glowing ghost inlays and a wavy ghost-hem end cap. */
   static KnifeMesh butterflyHandle(int side) {
      KnifeMesh.Voxels v = new KnifeMesh.Voxels();
      int inner = side > 0 ? 1 : -1;
      int outer = side > 0 ? 2 : -2;
      int cap = side > 0 ? 3 : -3;

      for (int x = -27; x <= 0; x++) {
         for (int y = -2; y <= 2; y++) {
            boolean corner = x == 0 && Math.abs(y) == 2;
            boolean hem = x == -27 && Math.abs(y) == 1;
            if (!corner && !hem) {
               v.set(x, y, inner, 4, grain(x, y, inner));
               int ink = 3;
               if (ghostInlay(x + 10, y) || ghostInlay(x + 21, y)) {
                  ink = 6;
               }

               if (y == 0 && (x == -2 || x == -25)) {
                  ink = 5;
               }

               v.set(x, y, outer, ink, grain(x, y, outer));
            }
         }
      }

      v.set(-2, 0, cap, 5, 1.0F);
      v.set(-25, 0, cap, 5, 1.0F);
      if (side < 0) {
         v.set(-28, 0, inner, 5, 1.0F);
         v.set(-28, 1, inner, 5, 1.0F);
         v.set(-29, 1, inner, 5, 1.0F);
      }

      return v.mesh(-29.0F, 0.0F);
   }

   private static float[] karambitCurve(float s) {
      float x = 5.5F;
      float y = 0.5F;
      float step = 0.05F;

      for (float t = 0.0F; t < s; t += step) {
         float heading = -(0.04F * t + 0.0026F * t * t);
         x += (float)Math.cos(heading) * step;
         y += (float)Math.sin(heading) * step;
      }

      float heading = -(0.04F * s + 0.0026F * s * s);
      return new float[]{x, y, (float)Math.cos(heading), (float)Math.sin(heading)};
   }

   private static float[] karambitTip() {
      float[] c = karambitCurve(21.0F);
      return new float[]{c[0] * 2.0F, c[1] * 2.0F};
   }

   /**
    * Soul Sickle: a curved scythe blade with a serrated "fang" spine and a glowing soul wave,
    * a handle with a ghost inlay and a ghost-head finger ring (eyes + wavy hem).
    * Keeps the same ring position and blade curve as the inspect animation expects.
    */
   static KnifeMesh karambit() {
      KnifeMesh.Voxels v = new KnifeMesh.Voxels();
      int k = 2;
      float ringX = -16.0F / k;
      float ringY = -1.0F / k;

      for (int x = Math.round((ringX + 2.4F) * k); x < 6 * k; x++) {
         float px = (x + 0.5F) / k;
         float middle = 0.5F - (float)Math.pow((5.0F - px) / 11.0F, 2.0);

         for (int y = -6 * k; y <= 4 * k; y++) {
            float across = (y + 0.5F) / k - middle;
            if (!(Math.abs(across) > 2.45F)) {
               v.set(x, y, 0, 5, grain(x, y, 0));
               boolean rivet = Math.hypot(px + 3.0F, across) < 0.7F || Math.hypot(px - 2.5F, across) < 0.7F;
               boolean ghost = sickleGhost(px, across);
               boolean rim = Math.abs(across) > 1.95F;

               for (int z : new int[]{-1, 1}) {
                  int ink = rivet ? 5 : (ghost ? 6 : (rim ? 4 : 3));
                  v.set(x, y, z, ink, grain(x, y, z));
               }

               if (rivet) {
                  v.set(x, y, -2, 5, 1.0F);
                  v.set(x, y, 2, 5, 1.0F);
               }
            }
         }
      }

      for (int x = Math.round((ringX - 4.2F) * k); x <= Math.round((ringX + 3.4F) * k); x++) {
         for (int y = Math.round((ringY - 4.4F) * k); y <= Math.round((ringY + 3.4F) * k); y++) {
            float dx = (x + 0.5F) / k - ringX;
            float dy = (y + 0.5F) / k - ringY;
            float d = (float)Math.sqrt(dx * dx + dy * dy);
            if (!v.filled(x, y, 0)) {
               boolean ring = !(d < 2.0F) && !(d > 3.0F);
               // wavy ghost hem hanging under the ring
               float wave = -3.0F - 0.75F * (float)Math.abs(Math.sin((dx + 4.0F) * 1.2F));
               boolean hem = dy < -1.0F && dy > wave && Math.abs(dx) < 2.9F && !(d < 2.0F);
               if (ring || hem) {
                  boolean eye = Math.hypot(dx + 1.45F, dy - 2.05F) < 0.5F || Math.hypot(dx - 1.45F, dy - 2.05F) < 0.5F;
                  float shade = ring && !(d > 2.75F) && !(d < 2.25F) ? 1.0F : 0.86F;
                  for (int z = -1; z <= 1; z++) {
                     v.set(x, y, z, eye ? 6 : 5, shade * grain(x, y, z));
                  }
               }
            }
         }
      }

      int samples = 420;
      float[][] curve = new float[samples + 1][];

      for (int i = 0; i <= samples; i++) {
         curve[i] = karambitCurve(21.0F * i / samples);
      }

      for (int x = 5 * k; x <= 31 * k; x++) {
         for (int y = -24 * k; y <= 6 * k; y++) {
            float px = (x + 0.5F) / k;
            float py = (y + 0.5F) / k;
            int best = 0;
            float bestDistance = Float.MAX_VALUE;

            for (int i = 0; i <= samples; i++) {
               float dx = px - curve[i][0];
               float dy = py - curve[i][1];
               float d = dx * dx + dy * dy;
               if (d < bestDistance) {
                  bestDistance = d;
                  best = i;
               }
            }

            float[] c = curve[best];
            float dx = px - c[0];
            float dy = py - c[1];
            float along = dx * c[2] + dy * c[3];
            float across = -dx * c[3] + dy * c[2];
            if ((best != 0 || !(along < -0.5F)) && (best != samples || !(along > 0.3F))) {
               float left = 1.0F - (float)best / samples;
               float spine = 3.3F * (float)Math.pow(left, 0.55) + 0.15F;
               float edge = 2.9F * (float)Math.pow(left, 1.1) + 0.1F;
               boolean fang = left > 0.3F && left < 0.92F && across > spine - 1.1F && (best / 26) % 2 == 0;
               if (!(across > spine) && !(across < -edge) && !fang && !v.filled(x, y, 0)) {
                  float wave = 0.5F * (spine - edge) - 0.2F + 0.55F * (float)Math.sin(best * 0.06F) * left;
                  boolean soul = left > 0.12F && Math.abs(across - wave) < 0.5F;
                  int ink = across < -edge + 0.55F ? 2 : (across > spine - 0.55F ? 1 : (soul ? 6 : 0));
                  v.set(x, y, 0, ink, grain(x, y, 0));
               }
            }
         }
      }

      return v.mesh(5.0F * k, 27.0F * k);
   }

   /** Ghost silhouette inlay on the Soul Sickle handle (handle units: px along, across). */
   private static boolean sickleGhost(float px, float across) {
      float cx = -0.25F;
      float hx = px - cx;
      if (Math.abs(across) > 1.6F || Math.abs(hx) > 2.1F) {
         return false;
      }
      boolean eye = Math.hypot(hx - 0.65F, across + 0.55F) < 0.38F || Math.hypot(hx - 0.65F, across - 0.55F) < 0.38F;
      if (eye) {
         return false;
      }
      // head is round towards +px, hem is wavy towards -px
      float head = (float)Math.hypot(Math.max(0.0F, hx - 0.4F), across);
      float hem = -1.6F - 0.35F * (float)Math.abs(Math.sin(across * 2.6F));
      return head < 1.55F && hx > hem;
   }

   /** Spectre Saber scabbard: dark sheath with gold ends and two glowing ghost bands. */
   static KnifeMesh katanaScabbard() {
      KnifeMesh.Voxels v = new KnifeMesh.Voxels();

      for (int x = 1; x <= 51; x++) {
         int bow = katanaBow(Math.min(x, 48));
         boolean mouth = x <= 2;
         int low = mouth ? bow - 4 : bow - 3;
         int high = mouth ? bow + 3 : bow + 2;
         int thick = mouth ? 2 : 1;

         for (int y = low; y <= high; y++) {
            for (int z = -thick; z <= thick; z++) {
               boolean outside = y == low || y == high || Math.abs(z) == thick;
               int ink;
               if (mouth || x >= 50) {
                  ink = 8;
               } else if (outside && (ghostBand(x - 10, y - bow, z) || ghostBand(x - 34, y - bow, z))) {
                  ink = 6;
               } else {
                  ink = 4;
               }

               v.set(x, y, z, ink, ink == 4 ? 0.9F + 0.1F * grain(x, y, z) : grain(x, y, z));
            }
         }
      }

      int knob = katanaBow(16);
      v.set(16, knob + 3, 0, 8, 1.0F);
      v.set(17, knob + 3, 0, 8, 1.0F);
      return v.mesh(1.0F, 51.0F);
   }

   /** A small ghost drawn across the side of the scabbard (5 voxels long, eyes facing the hilt). */
   private static boolean ghostBand(int dx, int dy, int z) {
      if (dx < 0 || dx > 4) {
         return false;
      }
      int row = dy + 3;
      if (z == 0 && row != 0 && row != 5) {
         return false;
      }
      return dx == 0 ? (row % 2 == 0) : (dx == 4 ? row > 0 && row < 5 : !(dx == 3 && (row == 1 || row == 4)));
   }

   static float katanaCentre(float x) {
      return 0.0016F * (x - 3.0F) * (x - 3.0F);
   }

   static int katanaBow(int x) {
      return Math.round(0.0016F * (x - 3.0F) * (x - 3.0F));
   }

   /**
    * Spectre Saber: a curved blade with a glowing soul line, a wrapped grip with ghost-eye windows,
    * a ghost-shaped guard (round head, wavy hem, two eye holes) and a ghost-head pommel.
    */
   static KnifeMesh katana() {
      KnifeMesh.Voxels v = new KnifeMesh.Voxels();

      for (int x = -17; x <= -1; x++) {
         for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
               int ink;
               if (x == -1) {
                  ink = 8;
               } else if (x == -17) {
                  ink = 5;
               } else {
                  boolean face = Math.abs(y) == 1 ^ Math.abs(z) == 1;
                  boolean eyes = face && Math.floorMod(x, 5) == 1 && (y == 0 || z == 0);
                  ink = eyes ? 6 : 7;
               }

               v.set(x, y, z, ink, ink == 6 ? 1.0F : grain(x, y, z));
            }
         }
      }

      // ghost-head pommel
      for (int x = -20; x <= -18; x++) {
         for (int y = -2; y <= 2; y++) {
            for (int z = -1; z <= 1; z++) {
               float r = (float)Math.hypot(x + 18.5F, y * 0.8F);
               boolean hem = x == -20 && Math.abs(y) == 1;
               if (r <= 2.1F && !hem) {
                  v.set(x, y, z, 5, grain(x, y, z));
               }
            }
         }
      }
      v.set(-19, 1, 2, 6, 1.0F);
      v.set(-19, -1, 2, 6, 1.0F);
      v.set(-19, 1, -2, 6, 1.0F);
      v.set(-19, -1, -2, 6, 1.0F);

      // ghost-shaped guard
      for (int y = -5; y <= 4; y++) {
         for (int z = -4; z <= 4; z++) {
            boolean head = y >= 0 && Math.sqrt(y * y + z * z) <= 4.1;
            int hemBottom = Math.floorMod(z, 3) == 0 ? -5 : -4;
            boolean body = y < 0 && Math.abs(z) <= 4 && y >= hemBottom;
            boolean eye = y == 1 && (z == -2 || z == 2);
            if ((head || body) && !eye) {
               boolean rim = !(Math.sqrt(y * y + z * z) <= 3.0) && y >= 0 || Math.abs(z) == 4 || y == hemBottom;
               v.set(0, y, z, rim ? 8 : 5, grain(0, y, z));
            }
         }
      }

      for (int y = -1; y <= 1; y++) {
         for (int z = -1; z <= 1; z++) {
            v.set(1, y, z, 8, grain(1, y, z));
         }

         v.set(2, y, 0, 8, grain(2, y, 0));
      }

      for (int x = 3; x <= 48; x++) {
         int bow = katanaBow(x);
         int lowest = x >= 48 ? bow + 1 : (x >= 46 ? bow : (x >= 44 ? bow - 1 : bow - 2));
         int highest = x >= 48 ? bow + 1 : bow + 1;

         for (int y = lowest; y <= highest; y++) {
            int ink;
            if (y == lowest) {
               ink = 2;
            } else if (y == highest) {
               ink = 1;
            } else if (y == lowest + 1 && x > 4 && x < 44) {
               ink = Math.sin(x * 0.5) > -0.2 ? 6 : 0;
            } else {
               ink = 0;
            }

            v.set(x, y, 0, ink, ink == 6 ? 1.0F : grain(x, y, 0));
         }
      }

      return v.mesh(3.0F, 49.0F);
   }
}
