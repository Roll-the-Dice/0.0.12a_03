package com.mojang.minecraft.particle;

import com.mojang.minecraft.Player;
import com.mojang.minecraft.level.Level;
import com.mojang.minecraft.renderer.Tesselator;
import com.mojang.minecraft.renderer.Textures;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.opengl.GL11;

public final class ParticleEngine {
   public List particles = new ArrayList();
   private Textures textures;

   public ParticleEngine(Level var1, Textures var2) {
      this.textures = var2;
   }

   public final void render(Player var1, float var2, int var3) {
      if (this.particles.size() != 0) {
         GL11.glEnable(3553);
         int var4 = this.textures.loadTexture("/terrain.png", 9728);
         GL11.glBindTexture(3553, var4);
         float var26 = -((float)Math.cos(var1.yRot * Math.PI / 180.0));
         float var5;
         float var6 = -(var5 = -((float)Math.sin(var1.yRot * Math.PI / 180.0))) * (float)Math.sin(var1.xRot * Math.PI / 180.0);
         float var7 = var26 * (float)Math.sin(var1.xRot * Math.PI / 180.0);
         float var25 = (float)Math.cos(var1.xRot * Math.PI / 180.0);
         Tesselator var8 = Tesselator.instance;
         GL11.glColor4f(0.8F, 0.8F, 0.8F, 1.0F);
         var8.init();

         for (int var9 = 0; var9 < this.particles.size(); var9++) {
            Particle var10;
            if ((var10 = (Particle)this.particles.get(var9)).isLit() ^ var3 == 1) {
               float var18;
               float var19 = (var18 = (var10.tex % 16 + var10.uo / 4.0F) / 16.0F) + 0.015609375F;
               float var20;
               float var21 = (var20 = (var10.tex / 16 + var10.vo / 4.0F) / 16.0F) + 0.015609375F;
               float var22 = 0.1F * var10.size;
               float var23 = var10.xo + (var10.x - var10.xo) * var2;
               float var24 = var10.yo + (var10.y - var10.yo) * var2;
               float var27 = var10.zo + (var10.z - var10.zo) * var2;
               var8.vertexUV(var23 - var26 * var22 - var6 * var22, var24 - var25 * var22, var27 - var5 * var22 - var7 * var22, var18, var21);
               var8.vertexUV(var23 - var26 * var22 + var6 * var22, var24 + var25 * var22, var27 - var5 * var22 + var7 * var22, var18, var20);
               var8.vertexUV(var23 + var26 * var22 + var6 * var22, var24 + var25 * var22, var27 + var5 * var22 + var7 * var22, var19, var20);
               var8.vertexUV(var23 + var26 * var22 - var6 * var22, var24 - var25 * var22, var27 + var5 * var22 - var7 * var22, var19, var21);
            }
         }

         var8.flush();
         GL11.glDisable(3553);
      }
   }
}
