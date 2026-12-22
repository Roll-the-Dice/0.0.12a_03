package com.mojang.minecraft.level;

import com.mojang.minecraft.Minecraft;
import com.mojang.minecraft.level.tile.Tile;
import com.mojang.minecraft.phys.AABB;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Random;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.lwjgl.opengl.GL11;

public final class Level {
   public final int width;
   public final int depth;
   public final int height;
   public byte[] blocks;
   private int[] lightDepths;
   ArrayList listeners = new ArrayList();
   public Random random = new Random();
   public int randValue = this.random.nextInt();
   private Minecraft minecraft;
   public int unprocessed = 0;
   private int[] floodData = new int[1048576];

   public Level(Minecraft var1, int var2, int var3, int var4) {
      this.minecraft = var1;
      var3 = var1.width * 240 / var1.height;
      var2 = var1.height * 240 / var1.height;
      GL11.glClear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, var3, var2, 0.0, 100.0, 300.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -200.0F);
      var1.drawLoadingScreen("Loading level", "Reading..");
      this.width = 256;
      this.depth = 256;
      this.height = 64;
      this.blocks = new byte[256 << 8 << 6];
      this.lightDepths = new int[256 << 8];
      if (!this.load()) {
         this.generateMap();
      }
   }

   public final void generateMap() {
      this.minecraft.drawLoadingScreen("Generating level", "Raising..");
      LevelGen var1 = new LevelGen(this.width, this.depth, this.height);
      LevelGen var2 = var1;
      int var3 = var1.width;
      int var4 = var1.depth;
      int var5 = var1.height;
      int[] var6 = new NoiseMap(var1.random, 1, true).generate(var3, var4);
      int[] var7 = new NoiseMap(var1.random, 0, true).generate(var3, var4);
      int[] var8 = new NoiseMap(var1.random, 2, false).generate(var3, var4);
      int[] var9 = new NoiseMap(var1.random, 4, false).generate(var3, var4);
      int[] var10 = new NoiseMap(var1.random, 1, true).generate(var3, var4);
      byte[] var11 = new byte[var1.width * var1.depth * var1.height];
      int var12 = var5 / 2;

      for (int var13 = 0; var13 < var3; var13++) {
         for (int var14 = 0; var14 < var5; var14++) {
            for (int var15 = 0; var15 < var4; var15++) {
               int var16 = var6[var13 + var15 * var2.width];
               int var17 = var7[var13 + var15 * var2.width];
               int var18 = var8[var13 + var15 * var2.width];
               int var19 = var9[var13 + var15 * var2.width];
               if (var18 < 128) {
                  var17 = var16;
               }

               int var20 = var16;
               if (var17 > var16) {
                  var20 = var17;
               }

               var20 = (var20 - 128) / 8 + var12 - 1;
               int var21 = ((var10[var13 + var15 * var2.width] - 128) / 6 + var12 + var20) / 2;
               if (var19 < 92) {
                  var20 = var20 / 2 << 1;
               } else if (var19 < 160) {
                  var20 = var20 / 4 << 2;
               }

               if (var20 < var12 - 2) {
                  var20 = (var20 - var12) / 2 + var12;
               }

               if (var21 > var20 - 2) {
                  var21 = var20 - 2;
               }

               int var22 = (var14 * var2.depth + var15) * var2.width + var13;
               int var23 = 0;
               if (var14 == var20 && var14 >= var5 / 2) {
                  var23 = Tile.grass.id;
               }

               if (var14 < var20) {
                  var23 = Tile.dirt.id;
               }

               if (var14 <= var21) {
                  var23 = Tile.rock.id;
               }

               var11[var22] = (byte)var23;
            }
         }
      }

      this.blocks = var11;
      this.minecraft.drawLoadingScreen("Generating level", "Carving..");
      byte[] var30 = this.blocks;
      var2 = var1;
      var4 = var1.width;
      var5 = var1.depth;
      int var34 = var1.height;
      int var37 = var4 * var5 * var34 / 256 / 64;

      for (int var41 = 0; var41 < var37; var41++) {
         float var42 = var2.random.nextFloat() * var4;
         float var44 = var2.random.nextFloat() * var34;
         float var46 = var2.random.nextFloat() * var5;
         var12 = (int)(var2.random.nextFloat() + var2.random.nextFloat() * 150.0F);
         float var49 = (float)(var2.random.nextFloat() * Math.PI * 2.0);
         float var50 = 0.0F;
         float var52 = (float)(var2.random.nextFloat() * Math.PI * 2.0);
         float var54 = 0.0F;

         for (int var56 = 0; var56 < var12; var56++) {
            var42 = (float)(var42 + Math.sin(var49) * Math.cos(var52));
            var46 = (float)(var46 + Math.cos(var49) * Math.cos(var52));
            var44 = (float)(var44 + Math.sin(var52));
            var49 += var50 * 0.2F;
            float var51;
            var50 = (var51 = var50 * 0.9F) + (var2.random.nextFloat() - var2.random.nextFloat());
            float var53;
            var52 = (var53 = var52 + var54 * 0.5F) * 0.5F;
            float var55;
            var54 = (var55 = var54 * 0.9F) + (var2.random.nextFloat() - var2.random.nextFloat());
            float var57 = (float)(Math.sin(var56 * Math.PI / var12) * 2.5 + 1.0);

            for (int var58 = (int)(var42 - var57); var58 <= (int)(var42 + var57); var58++) {
               for (int var60 = (int)(var44 - var57); var60 <= (int)(var44 + var57); var60++) {
                  for (int var61 = (int)(var46 - var57); var61 <= (int)(var46 + var57); var61++) {
                     float var62 = var58 - var42;
                     float var63 = var60 - var44;
                     float var24 = var61 - var46;
                     if (var62 * var62 + var63 * var63 * 2.0F + var24 * var24 < var57 * var57
                        && var58 >= 1
                        && var60 >= 1
                        && var61 >= 1
                        && var58 < var2.width - 1
                        && var60 < var2.height - 1
                        && var61 < var2.depth - 1) {
                        int var25 = (var60 * var2.depth + var61) * var2.width + var58;
                        if (var30[var25] == Tile.rock.id) {
                           var30[var25] = 0;
                        }
                     }
                  }
               }
            }
         }
      }

      this.blocks = var30;
      this.minecraft.drawLoadingScreen("Generating level", "Watering..");
      long var29 = System.nanoTime();
      long var32 = 0L;
      int var26 = Tile.calmWater.id;

      for (int var38 = 0; var38 < this.width; var38++) {
         var32 = var32 + this.floodFill(var38, this.height / 2 - 1, 0, 0, var26) + this.floodFill(var38, this.height / 2 - 1, this.depth - 1, 0, var26);
      }

      for (int var39 = 0; var39 < this.depth; var39++) {
         var32 = var32 + this.floodFill(0, this.height / 2 - 1, var39, 0, var26) + this.floodFill(this.width - 1, this.height / 2 - 1, var39, 0, var26);
      }

      long var40 = System.nanoTime();
      this.minecraft.drawLoadingScreen("Generating level", "Melting..");
      int var27 = 0;

      for (int var35 = 0; var35 < 400; var35++) {
         int var43 = this.random.nextInt(this.width);
         int var45 = this.random.nextInt(this.height / 2);
         int var47 = this.random.nextInt(this.depth);
         if (this.getTile(var43, var45, var47) == 0) {
            var27++;
            var32 += this.floodFill(var43, var45, var47, 0, Tile.calmLava.id);
         }
      }

      System.out.println("LavaCount: " + var27);
      System.out.println("Flood filled " + var32 + " tiles in " + (var40 - var29) / 1000000.0 + " ms");
      this.calcLightDepths(0, 0, this.width, this.depth);

      for (int var36 = 0; var36 < this.listeners.size(); var36++) {
         ((LevelRenderer)this.listeners.get(var36)).allChanged();
      }
   }

   private boolean load() {
      try {
         DataInputStream var1;
         (var1 = new DataInputStream(new GZIPInputStream(new FileInputStream(new File("level.dat"))))).readFully(this.blocks);
         var1.close();
         this.calcLightDepths(0, 0, this.width, this.depth);

         for (int var3 = 0; var3 < this.listeners.size(); var3++) {
            ((LevelRenderer)this.listeners.get(var3)).allChanged();
         }

         return true;
      } catch (Exception var2) {
         var2.printStackTrace();
         return false;
      }
   }

   public final void save() {
      try {
         DataOutputStream var1;
         (var1 = new DataOutputStream(new GZIPOutputStream(new FileOutputStream(new File("level.dat"))))).write(this.blocks);
         var1.close();
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   private void calcLightDepths(int var1, int var2, int var3, int var4) {
      for (int var5 = var1; var5 < var1 + var3; var5++) {
         for (int var6 = var2; var6 < var2 + var4; var6++) {
            int var7 = this.lightDepths[var5 + var6 * this.width];
            int var8 = this.height - 1;

            Tile var14;
            while (var8 > 0 && ((var14 = Tile.tiles[this.getTile(var5, var8, var6)]) == null ? true : !var14.blocksLight())) {
               var8--;
            }

            this.lightDepths[var5 + var6 * this.width] = var8 + 1;
            if (var7 != var8) {
               int var9 = var7 < var8 ? var7 : var8;
               var7 = var7 > var8 ? var7 : var8;

               for (int var16 = 0; var16 < this.listeners.size(); var16++) {
                  ((LevelRenderer)this.listeners.get(var16)).setDirty(var5 - 1, var9 - 1, var6 - 1, var5 + 1, var7 + 1, var6 + 1);
               }
            }
         }
      }
   }

   public final boolean setTile(int var1, int var2, int var3, int var4) {
      if (var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < this.width && var2 < this.height && var3 < this.depth) {
         if (var4 == this.blocks[(var2 * this.depth + var3) * this.width + var1]) {
            return false;
         } else {
            this.blocks[(var2 * this.depth + var3) * this.width + var1] = (byte)var4;
            this.updateNeighbor(var1 - 1, var2, var3, var4);
            this.updateNeighbor(var1 + 1, var2, var3, var4);
            this.updateNeighbor(var1, var2 - 1, var3, var4);
            this.updateNeighbor(var1, var2 + 1, var3, var4);
            this.updateNeighbor(var1, var2, var3 - 1, var4);
            this.updateNeighbor(var1, var2, var3 + 1, var4);
            this.calcLightDepths(var1, var3, 1, 1);

            for (int var9 = 0; var9 < this.listeners.size(); var9++) {
               ((LevelRenderer)this.listeners.get(var9)).setDirty(var1 - 1, var2 - 1, var3 - 1, var1 + 1, var2 + 1, var3 + 1);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public final boolean setTileNoUpdate(int var1, int var2, int var3, int var4) {
      if (var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < this.width && var2 < this.height && var3 < this.depth) {
         if (var4 == this.blocks[(var2 * this.depth + var3) * this.width + var1]) {
            return false;
         } else {
            this.blocks[(var2 * this.depth + var3) * this.width + var1] = (byte)var4;
            return true;
         }
      } else {
         return false;
      }
   }

   private void updateNeighbor(int var1, int var2, int var3, int var4) {
      if (var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < this.width && var2 < this.height && var3 < this.depth) {
         Tile var5;
         if ((var5 = Tile.tiles[this.blocks[(var2 * this.depth + var3) * this.width + var1]]) != null) {
            var5.neighborChanged(this, var1, var2, var3, var4);
         }
      }
   }

   public final boolean isLit(int var1, int var2, int var3) {
      return var1 < 0 || var2 < 0 || var3 < 0 || var1 >= this.width || var2 >= this.height || var3 >= this.depth
         ? true
         : var2 >= this.lightDepths[var1 + var3 * this.width];
   }

   public final int getTile(int var1, int var2, int var3) {
      return var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < this.width && var2 < this.height && var3 < this.depth
         ? this.blocks[(var2 * this.depth + var3) * this.width + var1]
         : 0;
   }

   public final boolean containsLiquid(AABB var1, int var2) {
      int var3 = (int)Math.floor(var1.x0);
      int var4 = (int)Math.floor(var1.x1 + 1.0F);
      int var5 = (int)Math.floor(var1.y0);
      int var6 = (int)Math.floor(var1.y1 + 1.0F);
      int var7 = (int)Math.floor(var1.z0);
      int var11 = (int)Math.floor(var1.z1 + 1.0F);
      if (var3 < 0) {
         var3 = 0;
      }

      if (var5 < 0) {
         var5 = 0;
      }

      if (var7 < 0) {
         var7 = 0;
      }

      if (var4 > this.width) {
         var4 = this.width;
      }

      if (var6 > this.height) {
         var6 = this.height;
      }

      if (var11 > this.depth) {
         var11 = this.depth;
      }

      for (int var12 = var3; var12 < var4; var12++) {
         for (int var8 = var5; var8 < var6; var8++) {
            for (int var9 = var7; var9 < var11; var9++) {
               Tile var10;
               if ((var10 = Tile.tiles[this.getTile(var12, var8, var9)]) != null && var10.getLiquidType() == var2) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private long floodFill(int var1, int var2, int var3, int var4, int var5) {
      byte var21 = (byte)var5;
      ArrayList var22 = new ArrayList();
      int var6 = 0;
      int var7 = this.depth - 1;
      int var8 = this.width - 1;
      var6++;
      this.floodData[0] = ((var2 << 8) + var3 << 8) + var1;
      long var11 = 0L;
      var1 = this.width * this.depth;

      while (var6 > 0) {
         var2 = this.floodData[--var6];
         if (var6 == 0 && var22.size() > 0) {
            System.out.println("IT HAPPENED!");
            this.floodData = (int[])var22.remove(var22.size() - 1);
            var6 = this.floodData.length;
         }

         var3 = var2 >> 8 & var7;
         int var9 = var2 >> 16;

         int var10;
         int var13;
         for (var13 = var10 = var2 & var8; var10 > 0 && this.blocks[var2 - 1] == 0; var2--) {
            var10--;
         }

         while (var13 < this.width && this.blocks[var2 + var13 - var10] == 0) {
            var13++;
         }

         int var14 = var2 >> 8 & var7;
         int var15 = var2 >> 16;
         if (var14 != var3 || var15 != var9) {
            System.out.println("hoooly fuck");
         }

         boolean var25 = false;
         boolean var26 = false;
         boolean var16 = false;
         var11 += var13 - var10;

         for (int var24 = var10; var24 < var13; var24++) {
            this.blocks[var2] = var21;
            if (var3 > 0) {
               boolean var17;
               if ((var17 = this.blocks[var2 - this.width] == 0) && !var25) {
                  if (var6 == this.floodData.length) {
                     var22.add(this.floodData);
                     this.floodData = new int[1048576];
                     var6 = 0;
                  }

                  this.floodData[var6++] = var2 - this.width;
               }

               var25 = var17;
            }

            if (var3 < this.depth - 1) {
               boolean var27;
               if ((var27 = this.blocks[var2 + this.width] == 0) && !var26) {
                  if (var6 == this.floodData.length) {
                     var22.add(this.floodData);
                     this.floodData = new int[1048576];
                     var6 = 0;
                  }

                  this.floodData[var6++] = var2 + this.width;
               }

               var26 = var27;
            }

            if (var9 > 0) {
               boolean var28;
               if ((var28 = this.blocks[var2 - var1] == 0) && !var16) {
                  if (var6 == this.floodData.length) {
                     var22.add(this.floodData);
                     this.floodData = new int[1048576];
                     var6 = 0;
                  }

                  this.floodData[var6++] = var2 - var1;
               }

               var16 = var28;
            }

            var2++;
         }
      }

      return var11;
   }
}
