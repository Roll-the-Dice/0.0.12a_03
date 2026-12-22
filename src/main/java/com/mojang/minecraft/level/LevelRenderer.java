package com.mojang.minecraft.level;

import com.mojang.minecraft.HitResult;
import com.mojang.minecraft.Player;
import com.mojang.minecraft.level.tile.Tile;
import com.mojang.minecraft.renderer.Tesselator;
import com.mojang.minecraft.renderer.Textures;
import java.util.Arrays;
import org.lwjgl.opengl.GL11;

public final class LevelRenderer {
   public Level level;
   public Chunk[] chunks;
   private Chunk[] sortedChunks;
   private int xChunks;
   private int yChunks;
   private int zChunks;
   private Textures textures;
   public int surroundLists;
   public int drawDistance = 0;
   private float xOld = 0.0F;
   private float yOld = 0.0F;
   private float zOld = 0.0F;

   public LevelRenderer(Level var1, Textures var2) {
      this.level = var1;
      this.textures = var2;
      var1.listeners.add(this);
      this.xChunks = (var1.width + 16 - 1) / 16;
      this.yChunks = (var1.height + 16 - 1) / 16;
      this.zChunks = (var1.depth + 16 - 1) / 16;
      this.chunks = new Chunk[this.xChunks * this.yChunks * this.zChunks];
      this.sortedChunks = new Chunk[this.xChunks * this.yChunks * this.zChunks];

      for (int var11 = 0; var11 < this.xChunks; var11++) {
         for (int var3 = 0; var3 < this.yChunks; var3++) {
            for (int var4 = 0; var4 < this.zChunks; var4++) {
               int var5 = var11 << 4;
               int var6 = var3 << 4;
               int var7 = var4 << 4;
               int var8 = var11 + 1 << 4;
               int var9 = var3 + 1 << 4;
               int var10 = var4 + 1 << 4;
               if (var8 > var1.width) {
                  var8 = var1.width;
               }

               if (var9 > var1.height) {
                  var9 = var1.height;
               }

               if (var10 > var1.depth) {
                  var10 = var1.depth;
               }

               this.chunks[(var11 + var3 * this.xChunks) * this.zChunks + var4] = new Chunk(var1, var5, var6, var7, var8, var9, var10);
               this.sortedChunks[(var11 + var3 * this.xChunks) * this.zChunks + var4] = this.chunks[(var11 + var3 * this.xChunks) * this.zChunks + var4];
            }
         }
      }

      this.surroundLists = GL11.glGenLists(2);
      GL11.glNewList(this.surroundLists, 4864);
      this.compileSurroundingGround();
      GL11.glEndList();
      GL11.glNewList(this.surroundLists + 1, 4864);
      this.compileSurroundingWater();
      GL11.glEndList();
   }

   public final void render(Player var1, int var2) {
      GL11.glEnable(3553);
      GL11.glBindTexture(3553, this.textures.loadTexture("/terrain.png", 9728));
      float var3 = var1.x - this.xOld;
      float var4 = var1.y - this.yOld;
      float var5 = var1.z - this.zOld;
      if (var3 * var3 + var4 * var4 + var5 * var5 > 64.0F) {
         this.xOld = var1.x;
         this.yOld = var1.y;
         this.zOld = var1.z;
         Arrays.sort(this.sortedChunks, new DistanceSorter(var1));
      }

      for (int var6 = 0; var6 < this.sortedChunks.length; var6++) {
         if (this.sortedChunks[var6].visible) {
            var4 = 256 / (1 << this.drawDistance);
            if (this.drawDistance == 0 || this.sortedChunks[var6].distanceToSqr(var1) < var4 * var4) {
               this.sortedChunks[var6].render(var2);
            }
         }
      }

      GL11.glDisable(3553);
   }

   private void compileSurroundingGround() {
      GL11.glEnable(3553);
      GL11.glBindTexture(3553, this.textures.loadTexture("/rock.png", 9728));
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Tesselator var1 = Tesselator.instance;
      float var2 = 32.0F - 2.0F;
      var1.init();

      for (short var3 = -640; var3 < this.level.width + 640; var3 += 128) {
         for (short var4 = -640; var4 < this.level.depth + 640; var4 += 128) {
            float var5 = var2;
            if (var3 >= 0 && var4 >= 0 && var3 < this.level.width && var4 < this.level.depth) {
               var5 = 0.0F;
            }

            var1.vertexUV(var3, var5, var4 + 128, 0.0F, 128);
            var1.vertexUV(var3 + 128, var5, var4 + 128, 128, 128);
            var1.vertexUV(var3 + 128, var5, var4, 128, 0.0F);
            var1.vertexUV(var3, var5, var4, 0.0F, 0.0F);
         }
      }

      var1.flush();
      GL11.glBindTexture(3553, this.textures.loadTexture("/rock.png", 9728));
      GL11.glColor3f(0.8F, 0.8F, 0.8F);
      var1.init();

      for (short var6 = 0; var6 < this.level.width; var6 += 128) {
         var1.vertexUV(var6, 0.0F, 0.0F, 0.0F, 0.0F);
         var1.vertexUV(var6 + 128, 0.0F, 0.0F, 128, 0.0F);
         var1.vertexUV(var6 + 128, var2, 0.0F, 128, var2);
         var1.vertexUV(var6, var2, 0.0F, 0.0F, var2);
         var1.vertexUV(var6, var2, this.level.depth, 0.0F, var2);
         var1.vertexUV(var6 + 128, var2, this.level.depth, 128, var2);
         var1.vertexUV(var6 + 128, 0.0F, this.level.depth, 128, 0.0F);
         var1.vertexUV(var6, 0.0F, this.level.depth, 0.0F, 0.0F);
      }

      GL11.glColor3f(0.6F, 0.6F, 0.6F);

      for (short var7 = 0; var7 < this.level.depth; var7 += 128) {
         var1.vertexUV(0.0F, var2, var7, 0.0F, 0.0F);
         var1.vertexUV(0.0F, var2, var7 + 128, 128, 0.0F);
         var1.vertexUV(0.0F, 0.0F, var7 + 128, 128, var2);
         var1.vertexUV(0.0F, 0.0F, var7, 0.0F, var2);
         var1.vertexUV(this.level.width, 0.0F, var7, 0.0F, var2);
         var1.vertexUV(this.level.width, 0.0F, var7 + 128, 128, var2);
         var1.vertexUV(this.level.width, var2, var7 + 128, 128, 0.0F);
         var1.vertexUV(this.level.width, var2, var7, 0.0F, 0.0F);
      }

      var1.flush();
      GL11.glDisable(3042);
      GL11.glDisable(3553);
   }

   private void compileSurroundingWater() {
      GL11.glEnable(3553);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glBindTexture(3553, this.textures.loadTexture("/water.png", 9728));
      float var1 = 32.0F;
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      Tesselator var2 = Tesselator.instance;
      Tesselator.instance.init();

      for (short var3 = -640; var3 < this.level.width + 640; var3 += 128) {
         for (short var4 = -640; var4 < this.level.depth + 640; var4 += 128) {
            float var5 = var1 - 0.1F;
            if (var3 < 0 || var4 < 0 || var3 >= this.level.width || var4 >= this.level.depth) {
               var2.vertexUV(var3, var5, var4 + 128, 0.0F, 128);
               var2.vertexUV(var3 + 128, var5, var4 + 128, 128, 128);
               var2.vertexUV(var3 + 128, var5, var4, 128, 0.0F);
               var2.vertexUV(var3, var5, var4, 0.0F, 0.0F);
               var2.vertexUV(var3, var5, var4, 0.0F, 0.0F);
               var2.vertexUV(var3 + 128, var5, var4, 128, 0.0F);
               var2.vertexUV(var3 + 128, var5, var4 + 128, 128, 128);
               var2.vertexUV(var3, var5, var4 + 128, 0.0F, 128);
            }
         }
      }

      var2.flush();
      GL11.glDisable(3042);
      GL11.glDisable(3553);
   }

   public final void renderHit(Player var1, HitResult var2, int var3, int var4) {
      Tesselator var5 = Tesselator.instance;
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, ((float)Math.sin(System.currentTimeMillis() / 100.0) * 0.2F + 0.4F) * 0.5F);
      if (var3 == 0) {
         var5.init();

         for (int var9 = 0; var9 < 6; var9++) {
            Tile.renderFaceNoTexture(var1, var5, var2.x, var2.y, var2.z, var9);
         }

         var5.flush();
      } else {
         GL11.glBlendFunc(770, 771);
         float var10;
         GL11.glColor4f(
            var10 = (float)Math.sin(System.currentTimeMillis() / 100.0) * 0.2F + 0.8F,
            var10,
            var10,
            (float)Math.sin(System.currentTimeMillis() / 200.0) * 0.2F + 0.5F
         );
         GL11.glEnable(3553);
         int var7 = this.textures.loadTexture("/terrain.png", 9728);
         GL11.glBindTexture(3553, var7);
         int var8 = var2.x;
         var3 = var2.y;
         int var6 = var2.z;
         if (var2.face == 0) {
            var3--;
         }

         if (var2.face == 1) {
            var3++;
         }

         if (var2.face == 2) {
            var6--;
         }

         if (var2.face == 3) {
            var6++;
         }

         if (var2.face == 4) {
            var8--;
         }

         if (var2.face == 5) {
            var8++;
         }

         var5.init();
         var5.disableColor();
         Tile.tiles[var4].render(var5, this.level, 0, var8, var3, var6);
         Tile.tiles[var4].render(var5, this.level, 1, var8, var3, var6);
         var5.flush();
         GL11.glDisable(3553);
      }

      GL11.glDisable(3042);
   }

   public final void setDirty(int var1, int var2, int var3, int var4, int var5, int var6) {
      var1 /= 16;
      var4 /= 16;
      var2 /= 16;
      var5 /= 16;
      var3 /= 16;
      var6 /= 16;
      if (var1 < 0) {
         var1 = 0;
      }

      if (var2 < 0) {
         var2 = 0;
      }

      if (var3 < 0) {
         var3 = 0;
      }

      if (var4 >= this.xChunks) {
         var4 = this.xChunks - 1;
      }

      if (var5 >= this.yChunks) {
         var5 = this.yChunks - 1;
      }

      if (var6 >= this.zChunks) {
         var6 = this.zChunks - 1;
      }

      for (int var10 = var1; var10 <= var4; var10++) {
         for (int var7 = var2; var7 <= var5; var7++) {
            for (int var8 = var3; var8 <= var6; var8++) {
               this.chunks[(var10 + var7 * this.xChunks) * this.zChunks + var8].setDirty();
            }
         }
      }
   }

   public final void allChanged() {
      for (int var1 = 0; var1 < this.chunks.length; var1++) {
         this.chunks[var1].reset();
      }
   }
}
