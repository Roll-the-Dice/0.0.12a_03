package com.mojang.minecraft.renderer;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class Textures {
   private HashMap idMap = new HashMap();

   public final int loadTexture(String var1, int var2) {
      try {
         if (this.idMap.containsKey(var1)) {
            return (Integer)this.idMap.get(var1);
         } else {
            IntBuffer var14;
            (var14 = BufferUtils.createIntBuffer(1)).clear();
            GL11.glGenTextures(var14);
            var2 = var14.get(0);
            this.idMap.put(var1, var2);
            GL11.glBindTexture(3553, var2);
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            BufferedImage var11;
            int var13 = (var11 = ImageIO.read(Textures.class.getResourceAsStream(var1))).getWidth();
            int var3 = var11.getHeight();
            ByteBuffer var4 = BufferUtils.createByteBuffer(var13 * var3 << 2);
            int[] var5 = new int[var13 * var3];
            var11.getRGB(0, 0, var13, var3, var5, 0, var13);

            for (int var12 = 0; var12 < var5.length; var12++) {
               int var6 = var5[var12] >>> 24;
               int var7 = var5[var12] >> 16 & 0xFF;
               int var8 = var5[var12] >> 8 & 0xFF;
               int var9 = var5[var12] & 0xFF;
               var5[var12] = var6 << 24 | var9 << 16 | var8 << 8 | var7;
            }

            var4.asIntBuffer().put(var5);
            GLU.gluBuild2DMipmaps(3553, 6408, var13, var3, 6408, 5121, var4);
            return var2;
         }
      } catch (IOException var10) {
         throw new RuntimeException("!!");
      }
   }
}
