package com.mojang.minecraft;

public final class HitResult {
   public int x;
   public int y;
   public int z;
   public int face;

   public HitResult(int var1, int var2, int var3, int var4, int var5) {
      this.x = var2;
      this.y = var3;
      this.z = var4;
      this.face = var5;
   }

   float distanceTo(Player var1, int var2) {
      int var3 = this.x;
      int var4 = this.y;
      int var5 = this.z;
      if (var2 == 1) {
         if (this.face == 0) {
            var4--;
         }

         if (this.face == 1) {
            var4++;
         }

         if (this.face == 2) {
            var5--;
         }

         if (this.face == 3) {
            var5++;
         }

         if (this.face == 4) {
            var3--;
         }

         if (this.face == 5) {
            var3++;
         }
      }

      float var6 = var3 - var1.x;
      float var8 = var4 - var1.y;
      float var7 = var5 - var1.z;
      return var6 * var6 + var8 * var8 + var7 * var7;
   }
}
