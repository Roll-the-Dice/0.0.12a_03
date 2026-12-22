package com.mojang.minecraft.renderer;

import com.mojang.minecraft.phys.AABB;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class Frustum {
   private float[][] frustum = new float[6][4];
   private static Frustum instance = new Frustum();
   private FloatBuffer projBuffer = BufferUtils.createFloatBuffer(16);
   private FloatBuffer modelBuffer = BufferUtils.createFloatBuffer(16);
   private FloatBuffer clipBuffer = BufferUtils.createFloatBuffer(16);
   private float[] proj = new float[16];
   private float[] modl = new float[16];
   private float[] clip = new float[16];

   private Frustum() {
   }

   public static Frustum getInstance() {
      Frustum var0 = instance;
      ((Buffer)instance.projBuffer).clear();
      ((Buffer)var0.modelBuffer).clear();
      ((Buffer)var0.clipBuffer).clear();
      GL11.glGetFloat(2983, var0.projBuffer);
      GL11.glGetFloat(2982, var0.modelBuffer);
      ((Buffer)var0.projBuffer).flip().limit(16);
      var0.projBuffer.get(var0.proj);
      ((Buffer)var0.modelBuffer).flip().limit(16);
      var0.modelBuffer.get(var0.modl);
      var0.clip[0] = var0.modl[0] * var0.proj[0] + var0.modl[1] * var0.proj[4] + var0.modl[2] * var0.proj[8] + var0.modl[3] * var0.proj[12];
      var0.clip[1] = var0.modl[0] * var0.proj[1] + var0.modl[1] * var0.proj[5] + var0.modl[2] * var0.proj[9] + var0.modl[3] * var0.proj[13];
      var0.clip[2] = var0.modl[0] * var0.proj[2] + var0.modl[1] * var0.proj[6] + var0.modl[2] * var0.proj[10] + var0.modl[3] * var0.proj[14];
      var0.clip[3] = var0.modl[0] * var0.proj[3] + var0.modl[1] * var0.proj[7] + var0.modl[2] * var0.proj[11] + var0.modl[3] * var0.proj[15];
      var0.clip[4] = var0.modl[4] * var0.proj[0] + var0.modl[5] * var0.proj[4] + var0.modl[6] * var0.proj[8] + var0.modl[7] * var0.proj[12];
      var0.clip[5] = var0.modl[4] * var0.proj[1] + var0.modl[5] * var0.proj[5] + var0.modl[6] * var0.proj[9] + var0.modl[7] * var0.proj[13];
      var0.clip[6] = var0.modl[4] * var0.proj[2] + var0.modl[5] * var0.proj[6] + var0.modl[6] * var0.proj[10] + var0.modl[7] * var0.proj[14];
      var0.clip[7] = var0.modl[4] * var0.proj[3] + var0.modl[5] * var0.proj[7] + var0.modl[6] * var0.proj[11] + var0.modl[7] * var0.proj[15];
      var0.clip[8] = var0.modl[8] * var0.proj[0] + var0.modl[9] * var0.proj[4] + var0.modl[10] * var0.proj[8] + var0.modl[11] * var0.proj[12];
      var0.clip[9] = var0.modl[8] * var0.proj[1] + var0.modl[9] * var0.proj[5] + var0.modl[10] * var0.proj[9] + var0.modl[11] * var0.proj[13];
      var0.clip[10] = var0.modl[8] * var0.proj[2] + var0.modl[9] * var0.proj[6] + var0.modl[10] * var0.proj[10] + var0.modl[11] * var0.proj[14];
      var0.clip[11] = var0.modl[8] * var0.proj[3] + var0.modl[9] * var0.proj[7] + var0.modl[10] * var0.proj[11] + var0.modl[11] * var0.proj[15];
      var0.clip[12] = var0.modl[12] * var0.proj[0] + var0.modl[13] * var0.proj[4] + var0.modl[14] * var0.proj[8] + var0.modl[15] * var0.proj[12];
      var0.clip[13] = var0.modl[12] * var0.proj[1] + var0.modl[13] * var0.proj[5] + var0.modl[14] * var0.proj[9] + var0.modl[15] * var0.proj[13];
      var0.clip[14] = var0.modl[12] * var0.proj[2] + var0.modl[13] * var0.proj[6] + var0.modl[14] * var0.proj[10] + var0.modl[15] * var0.proj[14];
      var0.clip[15] = var0.modl[12] * var0.proj[3] + var0.modl[13] * var0.proj[7] + var0.modl[14] * var0.proj[11] + var0.modl[15] * var0.proj[15];
      var0.frustum[0][0] = var0.clip[3] - var0.clip[0];
      var0.frustum[0][1] = var0.clip[7] - var0.clip[4];
      var0.frustum[0][2] = var0.clip[11] - var0.clip[8];
      var0.frustum[0][3] = var0.clip[15] - var0.clip[12];
      normalizePlane(var0.frustum, 0);
      var0.frustum[1][0] = var0.clip[3] + var0.clip[0];
      var0.frustum[1][1] = var0.clip[7] + var0.clip[4];
      var0.frustum[1][2] = var0.clip[11] + var0.clip[8];
      var0.frustum[1][3] = var0.clip[15] + var0.clip[12];
      normalizePlane(var0.frustum, 1);
      var0.frustum[2][0] = var0.clip[3] + var0.clip[1];
      var0.frustum[2][1] = var0.clip[7] + var0.clip[5];
      var0.frustum[2][2] = var0.clip[11] + var0.clip[9];
      var0.frustum[2][3] = var0.clip[15] + var0.clip[13];
      normalizePlane(var0.frustum, 2);
      var0.frustum[3][0] = var0.clip[3] - var0.clip[1];
      var0.frustum[3][1] = var0.clip[7] - var0.clip[5];
      var0.frustum[3][2] = var0.clip[11] - var0.clip[9];
      var0.frustum[3][3] = var0.clip[15] - var0.clip[13];
      normalizePlane(var0.frustum, 3);
      var0.frustum[4][0] = var0.clip[3] - var0.clip[2];
      var0.frustum[4][1] = var0.clip[7] - var0.clip[6];
      var0.frustum[4][2] = var0.clip[11] - var0.clip[10];
      var0.frustum[4][3] = var0.clip[15] - var0.clip[14];
      normalizePlane(var0.frustum, 4);
      var0.frustum[5][0] = var0.clip[3] + var0.clip[2];
      var0.frustum[5][1] = var0.clip[7] + var0.clip[6];
      var0.frustum[5][2] = var0.clip[11] + var0.clip[10];
      var0.frustum[5][3] = var0.clip[15] + var0.clip[14];
      normalizePlane(var0.frustum, 5);
      return instance;
   }

   private static void normalizePlane(float[][] var0, int var1) {
      float var2 = (float)Math.sqrt(var0[var1][0] * var0[var1][0] + var0[var1][1] * var0[var1][1] + var0[var1][2] * var0[var1][2]);
      var0[var1][0] = var0[var1][0] / var2;
      var0[var1][1] = var0[var1][1] / var2;
      var0[var1][2] = var0[var1][2] / var2;
      var0[var1][3] = var0[var1][3] / var2;
   }

   public final boolean isVisible(AABB var1) {
      float var6 = var1.z1;
      float var5 = var1.y1;
      float var4 = var1.x1;
      float var3 = var1.z0;
      float var2 = var1.y0;
      float var9 = var1.x0;

      for (int var7 = 0; var7 < 6; var7++) {
         if (!(this.frustum[var7][0] * var9 + this.frustum[var7][1] * var2 + this.frustum[var7][2] * var3 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var4 + this.frustum[var7][1] * var2 + this.frustum[var7][2] * var3 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var9 + this.frustum[var7][1] * var5 + this.frustum[var7][2] * var3 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var4 + this.frustum[var7][1] * var5 + this.frustum[var7][2] * var3 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var9 + this.frustum[var7][1] * var2 + this.frustum[var7][2] * var6 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var4 + this.frustum[var7][1] * var2 + this.frustum[var7][2] * var6 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var9 + this.frustum[var7][1] * var5 + this.frustum[var7][2] * var6 + this.frustum[var7][3] > 0.0F)
            && !(this.frustum[var7][0] * var4 + this.frustum[var7][1] * var5 + this.frustum[var7][2] * var6 + this.frustum[var7][3] > 0.0F)) {
            return false;
         }
      }

      return true;
   }
}
