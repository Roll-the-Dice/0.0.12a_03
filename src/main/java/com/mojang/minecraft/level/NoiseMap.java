package com.mojang.minecraft.level;

import java.util.Random;

public final class NoiseMap {
   private Random random;
   private int octaves = 0;
   private int amplitude = 16;
   private boolean flatEdges;

   public NoiseMap(Random var1, int var2, boolean var3) {
      this.random = var1;
      this.octaves = var2;
      this.flatEdges = var3;
   }

   public final int[] generate(int var1, int var2) {
      int[] var3 = new int[var1 * var2];
      int var4 = this.octaves;
      int var5 = var1 >> var4;

      for (int var6 = 0; var6 < var2; var6 += var5) {
         for (int var7 = 0; var7 < var1; var7 += var5) {
            var3[var7 + var6 * var1] = (this.random.nextInt(256) - 128) * this.amplitude;
            if (this.flatEdges) {
               if (var7 != 0 && var6 != 0) {
                  boolean var8 = false;
                  var3[var7 + var6 * var1] = (this.random.nextInt(192) - 64) * this.amplitude;
               } else {
                  var3[var7 + var6 * var1] = 0;
               }
            }
         }
      }

      for (int var16 = var1 >> var4; var16 > 1; var16 /= 2) {
         int var18 = 256 * (var16 << var4);
         int var20 = var16 / 2;

         for (int var22 = 0; var22 < var2; var22 += var16) {
            for (int var9 = 0; var9 < var1; var9 += var16) {
               int var10 = var3[var9 % var1 + var22 % var2 * var1];
               int var11 = var3[(var9 + var16) % var1 + var22 % var2 * var1];
               int var12 = var3[var9 % var1 + (var22 + var16) % var2 * var1];
               int var13 = var3[(var9 + var16) % var1 + (var22 + var16) % var2 * var1];
               int var14 = (var10 + var12 + var11 + var13) / 4 + this.random.nextInt(var18 << 1) - var18;
               var3[var9 + var20 + (var22 + var20) * var1] = var14;
               if (this.flatEdges && (var9 == 0 || var22 == 0)) {
                  var3[var9 + var22 * var1] = 0;
               }
            }
         }

         for (int var23 = 0; var23 < var2; var23 += var16) {
            for (int var24 = 0; var24 < var1; var24 += var16) {
               int var25 = var3[var24 + var23 * var1];
               int var27 = var3[(var24 + var16) % var1 + var23 * var1];
               int var29 = var3[var24 + (var23 + var16) % var1 * var1];
               int var30 = var3[(var24 + var20 & var1 - 1) + (var23 + var20 - var16 & var2 - 1) * var1];
               int var31 = var3[(var24 + var20 - var16 & var1 - 1) + (var23 + var20 & var2 - 1) * var1];
               int var15 = var3[(var24 + var20) % var1 + (var23 + var20) % var2 * var1];
               var27 = (var25 + var27 + var15 + var30) / 4 + this.random.nextInt(var18 << 1) - var18;
               var25 = (var25 + var29 + var15 + var31) / 4 + this.random.nextInt(var18 << 1) - var18;
               var3[var24 + var20 + var23 * var1] = var27;
               var3[var24 + (var23 + var20) * var1] = var25;
            }
         }
      }

      int[] var17 = new int[var1 * var2];

      for (int var19 = 0; var19 < var2; var19++) {
         for (int var21 = 0; var21 < var1; var21++) {
            var17[var21 + var19 * var1] = var3[var21 % var1 + var19 % var2 * var1] / 512 + 128;
         }
      }

      return var17;
   }
}
