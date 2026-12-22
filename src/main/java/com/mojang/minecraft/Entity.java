package com.mojang.minecraft;

import com.mojang.minecraft.level.Level;
import com.mojang.minecraft.level.tile.Tile;
import com.mojang.minecraft.phys.AABB;
import java.util.ArrayList;

public class Entity {
   private Level level;
   public float xo;
   public float yo;
   public float zo;
   public float x;
   public float y;
   public float z;
   public float xd;
   public float yd;
   public float zd;
   public float yRot;
   public float xRot;
   public AABB bb;
   public boolean onGround = false;
   public boolean removed = false;
   public float heightOffset = 0.0F;
   private float bbWidth = 0.6F;
   public float bbHeight = 1.8F;

   public Entity(Level var1) {
      this.level = var1;
      this.resetPos();
   }

   protected final void resetPos() {
      float var1 = (float)Math.random() * this.level.width;
      float var2 = this.level.height + 10;
      float var3 = (float)Math.random() * this.level.depth;
      this.setPos(var1, var2, var3);
   }

   public final void setSize(float var1, float var2) {
      this.bbWidth = var1;
      this.bbHeight = var2;
   }

   public final void setPos(float var1, float var2, float var3) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
      float var4 = this.bbWidth / 2.0F;
      float var5 = this.bbHeight / 2.0F;
      this.bb = new AABB(var1 - var4, var2 - var5, var3 - var4, var1 + var4, var2 + var5, var3 + var4);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
   }

   public final void move(float var1, float var2, float var3) {
      float var4 = var1;
      float var5 = var2;
      float var6 = var3;
      Level var10000 = this.level;
      AABB var9 = this.bb;
      float var7 = this.bb.x0;
      float var8 = var9.y0;
      float var13 = var9.z0;
      float var14 = var9.x1;
      float var15 = var9.y1;
      float var16 = var9.z1;
      if (var1 < 0.0F) {
         var7 += var1;
      }

      if (var1 > 0.0F) {
         var14 += var1;
      }

      if (var2 < 0.0F) {
         var8 += var2;
      }

      if (var2 > 0.0F) {
         var15 += var2;
      }

      if (var3 < 0.0F) {
         var13 += var3;
      }

      if (var3 > 0.0F) {
         var16 += var3;
      }

      AABB var10 = new AABB(var7, var8, var13, var14, var15, var16);
      Level var24 = var10000;
      ArrayList var11 = new ArrayList();
      int var12 = (int)Math.floor(var10.x0);
      int var18 = (int)Math.floor(var10.x1 + 1.0F);
      int var20 = (int)Math.floor(var10.y0);
      int var42 = (int)Math.floor(var10.y1 + 1.0F);
      int var43 = (int)Math.floor(var10.z0);
      int var44 = (int)Math.floor(var10.z1 + 1.0F);

      for (int var45 = var12; var45 < var18; var45++) {
         for (int var28 = var20; var28 < var42; var28++) {
            for (int var35 = var43; var35 < var44; var35++) {
               if (var45 >= 0 && var28 >= 0 && var35 >= 0 && var45 < var24.width && var28 < var24.height && var35 < var24.depth) {
                  Tile var46;
                  AABB var47;
                  if ((var46 = Tile.tiles[var24.getTile(var45, var28, var35)]) != null && (var47 = var46.getAABB(var45, var28, var35)) != null) {
                     var11.add(var47);
                  }
               } else {
                  AABB var17;
                  if ((var45 < 0 || var28 < 0 || var35 < 0 || var45 >= var24.width || var35 >= var24.depth)
                     && (var17 = Tile.unbreakable.getAABB(var45, var28, var35)) != null) {
                     var11.add(var17);
                  }
               }
            }
         }
      }

      ArrayList var19 = var11;

      for (int var21 = 0; var21 < var19.size(); var21++) {
         AABB var48 = (AABB)var19.get(var21);
         float var32 = var2;
         var10 = this.bb;
         var9 = var48;
         float var49;
         if (var10.x1 <= var9.x0 || var10.x0 >= var9.x1) {
            var49 = var2;
         } else if (!(var10.z1 <= var9.z0) && !(var10.z0 >= var9.z1)) {
            float var36;
            if (var2 > 0.0F && var10.y1 <= var9.y0 && (var36 = var9.y0 - var10.y1) < var2) {
               var32 = var36;
            }

            float var37;
            if (var32 < 0.0F && var10.y0 >= var9.y1 && (var37 = var9.y1 - var10.y0) > var32) {
               var32 = var37;
            }

            var49 = var32;
         } else {
            var49 = var2;
         }

         var2 = var49;
      }

      this.bb.move(0.0F, var2, 0.0F);

      for (int var22 = 0; var22 < var19.size(); var22++) {
         AABB var50 = (AABB)var19.get(var22);
         float var33 = var1;
         var10 = this.bb;
         var9 = var50;
         float var51;
         if (var10.y1 <= var9.y0 || var10.y0 >= var9.y1) {
            var51 = var1;
         } else if (!(var10.z1 <= var9.z0) && !(var10.z0 >= var9.z1)) {
            float var38;
            if (var1 > 0.0F && var10.x1 <= var9.x0 && (var38 = var9.x0 - var10.x1) < var1) {
               var33 = var38;
            }

            float var39;
            if (var33 < 0.0F && var10.x0 >= var9.x1 && (var39 = var9.x1 - var10.x0) > var33) {
               var33 = var39;
            }

            var51 = var33;
         } else {
            var51 = var1;
         }

         var1 = var51;
      }

      this.bb.move(var1, 0.0F, 0.0F);

      for (int var23 = 0; var23 < var19.size(); var23++) {
         AABB var52 = (AABB)var19.get(var23);
         float var34 = var3;
         var10 = this.bb;
         var9 = var52;
         float var53;
         if (var10.x1 <= var9.x0 || var10.x0 >= var9.x1) {
            var53 = var3;
         } else if (!(var10.y1 <= var9.y0) && !(var10.y0 >= var9.y1)) {
            float var40;
            if (var3 > 0.0F && var10.z1 <= var9.z0 && (var40 = var9.z0 - var10.z1) < var3) {
               var34 = var40;
            }

            float var41;
            if (var34 < 0.0F && var10.z0 >= var9.z1 && (var41 = var9.z1 - var10.z0) > var34) {
               var34 = var41;
            }

            var53 = var34;
         } else {
            var53 = var3;
         }

         var3 = var53;
      }

      this.bb.move(0.0F, 0.0F, var3);
      this.onGround = var5 != var2 && var5 < 0.0F;
      if (var4 != var1) {
         this.xd = 0.0F;
      }

      if (var5 != var2) {
         this.yd = 0.0F;
      }

      if (var6 != var3) {
         this.zd = 0.0F;
      }

      this.x = (this.bb.x0 + this.bb.x1) / 2.0F;
      this.y = this.bb.y0 + this.heightOffset;
      this.z = (this.bb.z0 + this.bb.z1) / 2.0F;
   }

   public final boolean isInWater() {
      return this.level.containsLiquid(this.bb, 1);
   }

   public final boolean isInLava() {
      return this.level.containsLiquid(this.bb, 2);
   }

   public final void moveRelative(float var1, float var2, float var3) {
      float var4;
      if (!((var4 = var1 * var1 + var2 * var2) < 0.01F)) {
         var4 = var3 / (float)Math.sqrt(var4);
         var1 *= var4;
         var2 *= var4;
         var3 = (float)Math.sin(this.yRot * Math.PI / 180.0);
         var4 = (float)Math.cos(this.yRot * Math.PI / 180.0);
         this.xd += var1 * var4 - var2 * var3;
         this.zd += var2 * var4 + var1 * var3;
      }
   }

   public final boolean isLit() {
      int var1 = (int)this.x;
      int var2 = (int)this.y;
      int var3 = (int)this.z;
      return this.level.isLit(var1, var2, var3);
   }

   public void render(float var1) {
   }
}
