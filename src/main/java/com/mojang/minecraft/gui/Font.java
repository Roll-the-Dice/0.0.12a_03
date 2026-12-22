package com.mojang.minecraft.gui;

import com.mojang.minecraft.renderer.Tesselator;
import com.mojang.minecraft.renderer.Textures;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.lwjgl.opengl.GL11;

public final class Font {
   private int[] charWidths = new int[256];
   private int fontTexture = 0;

   public Font(String var1, Textures var2) {
      BufferedImage var3;
      try {
         var3 = ImageIO.read(Textures.class.getResourceAsStream(var1));
      } catch (IOException var13) {
         throw new RuntimeException(var13);
      }

      int var4 = var3.getWidth();
      int var5 = var3.getHeight();
      int[] var6 = new int[var4 * var5];
      var3.getRGB(0, 0, var4, var5, var6, 0, var4);

      for (int var14 = 0; var14 < 128; var14++) {
         var5 = var14 % 16;
         int var7 = var14 / 16;
         int var8 = 0;

         for (boolean var9 = false; var8 < 8 && !var9; var8++) {
            int var10 = (var5 << 3) + var8;
            var9 = true;

            for (int var11 = 0; var11 < 8 && var9; var11++) {
               int var12 = ((var7 << 3) + var11) * var4;
               if ((var6[var10 + var12] & 0xFF) > 128) {
                  var9 = false;
               }
            }
         }

         if (var14 == 32) {
            var8 = 4;
         }

         this.charWidths[var14] = var8;
      }

      this.fontTexture = var2.loadTexture(var1, 9728);
   }

   public final void drawShadow(String var1, int var2, int var3, int var4) {
      this.draw(var1, var2 + 1, var3 + 1, var4, true);
      this.draw(var1, var2, var3, var4, false);
   }

   private void draw(String var1, int var2, int var3, int var4, boolean var5) {
      char[] var12 = var1.toCharArray();
      if (var5) {
         var4 = (var4 & 16579836) >> 2;
      }

      GL11.glEnable(3553);
      GL11.glBindTexture(3553, this.fontTexture);
      Tesselator var6 = Tesselator.instance;
      Tesselator.instance.init();
      var6.color(var4);
      int var7 = 0;

      for (int var8 = 0; var8 < var12.length; var8++) {
         if (var12[var8] == '&') {
            int var9 = ((var4 = "0123456789abcdef".indexOf(var12[var8 + 1])) & 8) << 3;
            int var10 = (var4 & 1) * 191 + var9;
            int var11 = ((var4 & 2) >> 1) * 191 + var9;
            var4 = ((var4 & 4) >> 2) * 191 + var9 << 16 | var11 << 8 | var10;
            var8 += 2;
            if (var5) {
               var4 = (var4 & 16579836) >> 2;
            }

            var6.color(var4);
         }

         var4 = var12[var8] % 16 << 3;
         int var16 = var12[var8] / 16 << 3;
         var6.vertexUV(var2 + var7, var3 + 8, 0.0F, var4 / 128.0F, (var16 + 8) / 128.0F);
         var6.vertexUV(var2 + var7 + 8, var3 + 8, 0.0F, (var4 + 8) / 128.0F, (var16 + 8) / 128.0F);
         var6.vertexUV(var2 + var7 + 8, var3, 0.0F, (var4 + 8) / 128.0F, var16 / 128.0F);
         var6.vertexUV(var2 + var7, var3, 0.0F, var4 / 128.0F, var16 / 128.0F);
         var7 += this.charWidths[var12[var8]];
      }

      var6.flush();
      GL11.glDisable(3553);
   }

   public final int width(String var1) {
      char[] var4 = var1.toCharArray();
      int var2 = 0;

      for (int var3 = 0; var3 < var4.length; var3++) {
         if (var4[var3] == '&') {
            var3++;
         } else {
            var2 += this.charWidths[var4[var3]];
         }
      }

      return var2;
   }
}
